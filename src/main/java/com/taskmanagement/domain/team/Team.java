package com.taskmanagement.domain.team;

import com.taskmanagement.domain.common.BaseEntity;
import com.taskmanagement.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "teams", indexes = {
    @Index(name = "idx_team_name", columnList = "name"),
    @Index(name = "idx_team_leader", columnList = "leader_id")
})
public class Team extends BaseEntity {

    @NotBlank
    @Size(min = 2, max = 100)
    @Column(unique = true, nullable = false)
    private String name;

    @Size(max = 500)
    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_id")
    private User leader;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "team_members",
        joinColumns = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> members = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeamStatus status = TeamStatus.ACTIVE;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "team_skills", joinColumns = @JoinColumn(name = "team_id"))
    @Column(name = "skill")
    private Set<String> requiredSkills = new HashSet<>();

    @Column(name = "max_members")
    private Integer maxMembers = 20;

    // Constructors
    public Team() {}

    public Team(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Business methods
    public void addMember(User user) {
        if (this.members.size() < this.maxMembers) {
            this.members.add(user);
        }
    }

    public void removeMember(User user) {
        this.members.remove(user);
        if (this.leader != null && this.leader.equals(user)) {
            this.leader = null;
        }
    }

    public void assignLeader(User user) {
        if (this.members.contains(user)) {
            this.leader = user;
        }
    }

    public void addRequiredSkill(String skill) {
        this.requiredSkills.add(skill);
    }

    public void removeRequiredSkill(String skill) {
        this.requiredSkills.remove(skill);
    }

    public boolean hasMember(User user) {
        return this.members.contains(user);
    }

    public boolean isFull() {
        return this.members.size() >= this.maxMembers;
    }

    public int getMemberCount() {
        return this.members.size();
    }

    public boolean canAcceptMember() {
        return this.members.size() < this.maxMembers;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public User getLeader() { return leader; }
    public void setLeader(User leader) { this.leader = leader; }

    public Set<User> getMembers() { return members; }
    public void setMembers(Set<User> members) { this.members = members; }

    public TeamStatus getStatus() { return status; }
    public void setStatus(TeamStatus status) { this.status = status; }

    public Set<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(Set<String> requiredSkills) { this.requiredSkills = requiredSkills; }

    public Integer getMaxMembers() { return maxMembers; }
    public void setMaxMembers(Integer maxMembers) { this.maxMembers = maxMembers; }
}
