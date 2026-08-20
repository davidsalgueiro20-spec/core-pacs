package com.undima.core_pacs.schedule;
import com.undima.core_pacs.entity.OrthancSyncPointer;
import com.undima.core_pacs.integration.OrthancApiClient;
import com.undima.core_pacs.dto.orthanc.OrthancStudyDTO;
import com.undima.core_pacs.repository.OrthancSyncPointerRepository;
import com.undima.core_pacs.service.StudySyncService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class OrthancPollingScheduler {

    private static final String SERVICE_KEY = "ORTHANC_POLLING_SERVICE";
    private final RestClient restClient;
    private final OrthancApiClient orthancApiClient;
    private final StudySyncService studySyncService;
    private final OrthancSyncPointerRepository pointerRepository;
    private int lastProcessedChange = 0;

    public OrthancPollingScheduler(OrthancApiClient orthancApiClient,
                                   StudySyncService studySyncService,
                                   OrthancSyncPointerRepository pointerRepository,
                                   @Value("${orthanc.url}") String orthancUrl,
                                   @Value("${orthanc.username}") String orthancUser,
                                   @Value("${orthanc.password}") String orthancPass) {
        this.restClient = RestClient.builder()
                .baseUrl(orthancUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(orthancUser, orthancPass))
                .build();
        this.orthancApiClient = orthancApiClient;
        this.studySyncService = studySyncService;
        this.pointerRepository = pointerRepository;
    }
    // Carrega o ponteiro salvo no banco de dados na inicialização da aplicação
    @PostConstruct
    public void initPointer() {
        this.lastProcessedChange = pointerRepository.findById(SERVICE_KEY)
                .map(OrthancSyncPointer::getLastProcessedChange)
                .orElse(0);
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 10000)
    @Transactional
    public void checkForNewStudies() {
        Map response = restClient.get()
                .uri("/changes?since={since}&limit=100", lastProcessedChange)
                .retrieve()
                .body(Map.class);
        if (response == null || !response.containsKey("Changes")) return;
        List<Map<String, Object>> changes = (List<Map<String, Object>>) response.get("Changes");
        if (changes.isEmpty()) return;
        int newLastSeq = lastProcessedChange;
        for (Map<String, Object> change : changes) {
            String changeType = (String) change.get("ChangeType");
            String orthancStudyId = (String) change.get("ID");
            int seq = (Integer) change.get("Seq");
            // Processa apenas exames completos / estáveis
            if ("StableStudy".equals(changeType)) {
                OrthancStudyDTO studyDTO = orthancApiClient.getStudyById(orthancStudyId);
                studySyncService.syncStudyFromOrthanc(studyDTO, 1L, "POLLING_SERVICE");
            }
            newLastSeq = seq;
        }
        // Atualiza a memória e persiste a nova posição no banco de dados
        if (newLastSeq != lastProcessedChange) {
            this.lastProcessedChange = newLastSeq;
            pointerRepository.save(new OrthancSyncPointer(SERVICE_KEY, this.lastProcessedChange));
        }
    }
}