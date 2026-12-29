package com.cems.server.usecase.admin;

import com.cems.server.common.Normalizer;
import com.cems.server.model.dto.PageResponse;
import com.cems.server.model.dto.TransferSummaryDto;
import com.cems.server.model.entity.TransferEntity;
import com.cems.server.repository.TransferRepo;
import com.cems.server.usecase.account.TransferSummaryMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
public class ListTransfersService {

    // Newest first; the id tie-breaker keeps page order stable when transfers share the same time
    private static final Sort NEWEST_FIRST =
            Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.ASC, "id"));

    private final TransferRepo transferRepo;
    private final TransferSummaryMapper transferSummaryMapper;
    private final Normalizer normalizer;

    public ListTransfersService(TransferRepo transferRepo,
                                TransferSummaryMapper transferSummaryMapper,
                                Normalizer normalizer) {
        this.transferRepo = transferRepo;
        this.transferSummaryMapper = transferSummaryMapper;
        this.normalizer = normalizer;
    }

    @Transactional(readOnly = true)
    public PageResponse<TransferSummaryDto> execute(int page, int size, String keyword,
                                                    LocalDate from, LocalDate to) {
        Specification<TransferEntity> spec =
                TransferSpecifications.search(normalizer.normalize(keyword), from, to);

        Page<TransferEntity> transfers =
                transferRepo.findAll(spec, PageRequest.of(page, size, NEWEST_FIRST));
        Map<UUID, String> ownerNames = transferSummaryMapper.findOwnerNames(transfers);

        return PageResponse.from(transfers.map(transfer -> transferSummaryMapper.toDto(transfer, ownerNames)));
    }
}
