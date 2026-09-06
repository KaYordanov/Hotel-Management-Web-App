    package com.hotel.app.entities;

    import jakarta.persistence.*;

    import java.time.LocalDateTime;
    import java.util.ArrayList;
    import java.util.List;

    @Entity
    @Table(name = "orders")
    public class Order {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "server_id", nullable = false)
        private User server;
        @Column(name = "created_at")
        private LocalDateTime createdAt;
        @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<OrderItem> items = new ArrayList<>();

        public Order() {
        }

        public Order(User server) {
            this.server = server;
        }

        @PrePersist
        protected void onCreate() {
            this.createdAt = LocalDateTime.now();
        }

        public void addDrink(Drink drink, int quantity) {
            OrderItem item = new OrderItem(this, drink, quantity);
            this.items.add(item);
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public User getServer() {
            return server;
        }

        public void setServer(User server) {
            this.server = server;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public List<OrderItem> getItems() {
            return items;
        }

        public void setItems(List<OrderItem> items) {
            this.items = items;
        }
    }
