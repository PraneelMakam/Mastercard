package MasterCard.Mastercard.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "team")
public class TeamEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    // manager_user_id FK → users.id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_user_id") // nullable
    private UserEntity manager;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    // Optional: back-reference to all users in this team
    @OneToMany(mappedBy = "team", fetch = FetchType.LAZY)
    private List<UserEntity> users;

    // ------------------------------------------------------------
    // Constructors
    // ------------------------------------------------------------

    public TeamEntity() {
        // JPA requires a no-args constructor
    }

    public TeamEntity(Long id, String name, UserEntity manager, OffsetDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.manager = manager;
        this.createdAt = createdAt;
    }

    public TeamEntity(String name) {
        this.name = name;
    }

    // ------------------------------------------------------------
    // Getters & Setters
    // ------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UserEntity getManager() {
        return manager;
    }

    public void setManager(UserEntity manager) {
        this.manager = manager;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<UserEntity> getUsers() {
        return users;
    }

    public void setUsers(List<UserEntity> users) {
        this.users = users;
    }

    // ------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------

    @Override
    public String toString() {
        return "TeamEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", managerId=" + (manager != null ? manager.getId() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}
