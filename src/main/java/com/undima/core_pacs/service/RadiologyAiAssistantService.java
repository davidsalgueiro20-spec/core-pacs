package com.undima.core_pacs.service;

import com.undima.core_pacs.dto.ai.RadiologyDraftReportDTO;
import com.undima.core_pacs.dto.ai.RadiologyStudyContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;

@Slf4j
@Service
public class RadiologyAiAssistantService {

    private final ChatClient flashChatClient;
    private final ChatClient proChatClient;
    private final String flashModelName;
    private final String proModelName;

    public RadiologyAiAssistantService(
            @Qualifier("flashChatClient") ChatClient flashChatClient,
            @Qualifier("proChatClient") ChatClient proChatClient,
            @Value("${pacs.ai.model.flash:gemini-1.5-flash}") String flashModelName,
            @Value("${pacs.ai.model.pro:gemini-1.5-pro}") String proModelName
            ) {
        this.flashChatClient = flashChatClient;
        this.proChatClient = proChatClient;
        this.flashModelName = flashModelName;
        this.proModelName = proModelName;
    }

    /**
     * Analisa o contexto clínico e a imagem de um exame radiológico para gerar um rascunho de laudo.
     *
     * @param context Objeto DTO contendo os metadados do paciente, modalidade e opção de modelo.
     * @param keyImageBytes Array de bytes da imagem do exame (formato JPEG/PNG extraído do frame DICOM).
     * @return DTO estruturado com a proposta de laudo radiológico.
     */
    public RadiologyDraftReportDTO analyzeStudy(RadiologyStudyContext context, byte[] keyImageBytes) {
        long startTime = System.currentTimeMillis();
        boolean isAdvancedRequested = Boolean.TRUE.equals(context.getUseAdvancedModel());
        RadiologyDraftReportDTO reportDTO;
        String modelUsed = isAdvancedRequested ? proModelName : flashModelName;
        boolean fallbackTriggered = false;
        log.info("Iniciando análise AI para o estudo UID: {}. Paciente: {}. Modelo Solicitado: {}",
                context.getStudyInstanceUid(),
                context.getPatientId(),
                isAdvancedRequested ? "Gemini 1.5 Pro" : "Gemini 1.5 Flash");
        // Tenta executar com o modelo pretendido; se falhar o Pro, executa o Fallback para Flash
        if (isAdvancedRequested) {
            try {
                reportDTO = executeAiCall(proChatClient, context, keyImageBytes);
            } catch (Exception ex) {
                log.warn("Falha na chamada ao modelo Pro para o estudo {}. Motivo: {}. Ativando fallback para Flash.", context.getStudyInstanceUid(), ex.getMessage());
                reportDTO = executeAiCall(flashChatClient, context, keyImageBytes);
                modelUsed = flashModelName;
                fallbackTriggered = true;
            }
        } else {
            reportDTO = executeAiCall(flashChatClient, context, keyImageBytes);
        }
        // Preenchimento dos dados do contexto e metadados de auditoria na resposta
        long elapsedTime = System.currentTimeMillis() - startTime;
        reportDTO.setStudyInstanceUid(context.getStudyInstanceUid());
        reportDTO.setModality(context.getModality());
        reportDTO.setModelUsed(modelUsed);
        reportDTO.setFallbackTriggered(fallbackTriggered);
        reportDTO.setInferenceTimeMs(elapsedTime);
        log.info("Análise concluída com sucesso para o estudo UID: {}. Modelo Efetivo: {} | Fallback: {} | Tempo: {} ms", context.getStudyInstanceUid(), modelUsed, fallbackTriggered, elapsedTime);
        return reportDTO;
    }

    /**
     * Método auxiliar privado para isolar a construção do prompt e chamada ao ChatClient.
     */
    private RadiologyDraftReportDTO executeAiCall(ChatClient client, RadiologyStudyContext context, byte[] keyImageBytes) {
        String systemPrompt = """
        És um assistente perito em radiologia médica para suporte à decisão clínica em sistemas PACS.
        Analisa os metadados do exame, o contexto clínico e a imagem fornecida.
        Gera uma proposta de laudo radiológico estritamente estruturada contendo:
        - Achados (findings)
        - Impressão / Conclusão (impression)
        - Recomendações Clínicas (recommendations como lista de textos)
        - Nível de urgência (urgency: NORMAL, ATTENTION_REQUIRED ou CRITICAL_URGENT)
        - Classificação padronizada (classificationStandard: BI-RADS, LI-RADS, PI-RADS ou N/A)
        - Nota de aviso legal (disclaimer: declaração obrigatória de que este laudo é gerado por IA e requer validação médica)
        Mantém uma linguagem médica formal, precisa e objetiva.
    """;

        String userPrompt = String.format("""
        === DADOS DO PACIENTE ===
        - ID: %s
        - Idade: %s
        - Género/Sexo: %s (DICOM Sex: %s)
        
        === DADOS DO ESTUDO (PACS) ===
        - Study Instance UID: %s
        - Modalidade: %s
        - Região Anatómica: %s
        - Descrição do Exame: %s
        
        === CONTEXTO CLÍNICO E HISTÓRICO ===
        - História Clínica: %s
        - Comparação com Estudo Anterior: %s
        - Relatório / Laudo Anterior: %s
        """,
                formatValue(context.getPatientId()),
                formatValue(context.getPatientAge()),
                formatValue(context.getPatientGender()),
                formatValue(context.getPatientSex()),
                formatValue(context.getStudyInstanceUid()),
                formatValue(context.getModality()),
                formatValue(context.getBodyPart()),
                formatValue(context.getStudyDescription()),
                formatValue(context.getClinicalHistory()),
                formatValue(context.getComparisonPriorStudy()),
                formatValue(context.getPreviousReport())
        );

        return client.prompt().system(systemPrompt).user(user -> {
                    user.text(userPrompt);
                    if (keyImageBytes != null && keyImageBytes.length > 0) {
                        user.media(MimeTypeUtils.IMAGE_JPEG, new ByteArrayResource(keyImageBytes));
                    }
                }).call().entity(RadiologyDraftReportDTO.class);
    }

    private String formatValue(String value) {
        return (value != null && !value.isBlank()) ? value : "Não informado / Não aplicável";
    }
}