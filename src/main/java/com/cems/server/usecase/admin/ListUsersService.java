package com.cems.server.usecase.admin;

import com.cems.server.common.Normalizer;
import com.cems.server.common.UserStatus;
import com.cems.server.model.dto.PageResponse;
import com.cems.server.model.dto.UserSummaryResponse;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListUsersService {

    private final UserRepo userRepo;
    private final Normalizer normalizer;

    public ListUsersService(UserRepo userRepo, Normalizer normalizer) {
        this.userRepo = userRepo;
        this.normalizer = normalizer;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserSummaryResponse> execute(
            int page, int size, String sortBy, Sort.Direction direction,
            String keyword, UserStatus status) {

        Specification<UserEntity> spec =
                UserSpecifications.search(status, normalizer.normalize(keyword));

        // The id tie-breaker keeps page order stable when many rows share the same value
        Sort sort = Sort.by(direction, sortBy).and(Sort.by(Sort.Direction.ASC, "id"));
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<UserEntity> users = userRepo.findAll(spec, pageable);
        return PageResponse.from(users.map(UserSummaryResponse::from));
    }
}
