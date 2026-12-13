package com.shop.product_service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.shop.product_service.entity.StockReservation;

public interface StockReservationRepository extends MongoRepository<StockReservation, Long> {}