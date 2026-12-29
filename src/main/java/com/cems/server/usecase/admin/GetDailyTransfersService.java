package com.cems.server.usecase.admin;

import com.cems.server.model.dto.DailyTransfersDto;
import com.cems.server.model.entity.TransferEntity;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaQuery;
import org.hibernate.query.criteria.JpaExpression;
import org.hibernate.query.criteria.JpaRoot;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class GetDailyTransfersService {

    private final EntityManager entityManager;

    public GetDailyTransfersService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // Both dates are inclusive. A day without transfers has no row.
    // A Specification can only filter rows, so the grouping is built here with the same Criteria API:
    // the database adds the numbers up, and no transfer is loaded into memory.
    @Transactional(readOnly = true)
    public List<DailyTransfersDto> execute(LocalDate from, LocalDate to) {
        HibernateCriteriaBuilder cb = entityManager.unwrap(Session.class).getCriteriaBuilder();
        JpaCriteriaQuery<DailyTransfersDto> query = cb.createQuery(DailyTransfersDto.class);
        JpaRoot<TransferEntity> transfer = query.from(TransferEntity.class);

        // A real SQL cast. The standard as() only changes the Java type, so the time would stay in the value.
        JpaExpression<LocalDate> day = cb.cast(transfer.get("createdAt"), LocalDate.class);
        JpaExpression<BigDecimal> amount = transfer.get("amount");
        JpaExpression<BigDecimal> fee = transfer.get("fee");

        query.select(cb.construct(DailyTransfersDto.class,
                        day, cb.count(transfer), cb.sum(amount), cb.sum(fee)))
                .where(TransferSpecifications.search(null, from, to).toPredicate(transfer, query, cb))
                .groupBy(day)
                .orderBy(cb.asc(day));

        return entityManager.createQuery(query).getResultList();
    }
}
