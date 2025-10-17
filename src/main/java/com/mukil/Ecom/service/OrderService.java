package com.mukil.Ecom.service;


import com.mukil.Ecom.model.Order;
import com.mukil.Ecom.model.OrderItem;
import com.mukil.Ecom.model.Product;
import com.mukil.Ecom.model.dto.OrderItemRequest;
import com.mukil.Ecom.model.dto.OrderItemResponse;
import com.mukil.Ecom.model.dto.OrderRequest;
import com.mukil.Ecom.model.dto.OrderResponse;
import com.mukil.Ecom.repo.OrderRepo;
import com.mukil.Ecom.repo.Productrepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private Productrepo productrepo;
    @Autowired
    private OrderRepo orderRepo;


    public OrderResponse placeOrder(OrderRequest orderRequest) {

        Order order=new Order();
        String orderId= "ORD"+UUID.randomUUID().toString().substring(0,8).toUpperCase();

        order.setOrderId(orderId);
        order.setCustomerName(orderRequest.customerName());
        order.setEmail(orderRequest.email());
        order.setStatus("Placed");
        order.setOrderDate(LocalDate.now());

        List<OrderItem> orderItems=new ArrayList<>();
        for(OrderItemRequest itemReq:orderRequest.items()){
            Product product=productrepo.findById(itemReq.productId()).orElseThrow(()-> new RuntimeException("Product not found"));
            product.setStockQuantity(product.getStockQuantity()-itemReq.quantity());
            productrepo.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.quantity());
            orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity())));
            orderItem.setOrder(order);

            orderItems.add(orderItem);


        }

        order.setOrderItems(orderItems);
        Order saved=orderRepo.save(order);

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for (OrderItem item : order.getOrderItems()) {
            OrderItemResponse orderItemResponse = new OrderItemResponse(
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getTotalPrice()
            );
            itemResponses.add(orderItemResponse);
        }

        OrderResponse orderResponse = new OrderResponse(
                saved.getOrderId(),
                saved.getCustomerName(),
                saved.getEmail(),
                saved.getStatus(),
                saved.getOrderDate(),
                itemResponses
        );

        return orderResponse;

    }




    @Transactional
    public List<OrderResponse> getAllOrders() {

        List<Order> orders = orderRepo.findAll();
        List<OrderResponse> orderResponses = new ArrayList<>();

        for (Order order : orders) {


            List<OrderItemResponse> itemResponses = new ArrayList<>();

            for(OrderItem item : order.getOrderItems()) {
                OrderItemResponse orderItemResponse = new OrderItemResponse(
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getTotalPrice()
                );
                itemResponses.add(orderItemResponse);

            }
            OrderResponse orderResponse = new OrderResponse(
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getEmail(),
                    order.getStatus(),
                    order.getOrderDate(),
                    itemResponses
            );
            orderResponses.add(orderResponse);
        }

        return orderResponses;

    }
}
