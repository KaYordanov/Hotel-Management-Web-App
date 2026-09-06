    package com.hotel.app.entities;

    import com.hotel.app.enums.Role;
    import jakarta.persistence.*;
    import java.math.BigDecimal;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Set;

    @Entity
    @Table(name = "users")
    public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id;
        @Column(name = "username", nullable = false, unique = true, length = 50)
        private String username;

        @Column(name = "first_name", nullable = true, length = 50)
        private String firstName;

        @Column(name = "last_name", nullable = false, length = 50)
        private String lastName;

        @Column(name = "email", nullable = false, unique = false, length = 100)
        private String email;

        @Column(name = "password", nullable = false, length = 255)
        private String password;

        @Column(name = "salary", precision = 10, scale = 2, nullable = true)
        private BigDecimal salary;

        @Enumerated(EnumType.STRING)
        @Column(name = "role", nullable = false)
        private Role role;

        @OneToMany(mappedBy = "createdBy")
        private List<Reservation> reservations = new ArrayList<>();

        public User() {
        }

        public User(Long id, String username, String firstName, String lastName, String email, String password, BigDecimal salary, Role role) {
            this.id = id;
            this.username = username;
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
            this.password = password;
            this.salary = salary;
            this.role = role;
        }

        @PreRemove
        private void preRemove() {

            for (Reservation reservation : reservations) {
                reservation.setCreatedBy(null);
            }
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public BigDecimal getSalary() {
            return salary;
        }

        public void setSalary(BigDecimal salary) {
            this.salary = salary;
        }

        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }

        public List<Reservation> getReservations() {
            return reservations;
        }

        public void setReservations(List<Reservation> reservations) {
            this.reservations = reservations;
        }
    }
