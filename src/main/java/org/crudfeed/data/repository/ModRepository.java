package org.crudfeed.data.repository;

import org.crudfeed.protocol.dto.mod.ModRoleInfoResponseDto;
import org.crudfeed.protocol.dto.mod.ModShowResponseDto;
import org.crudfeed.protocol.model.Role;
import org.crudfeed.data.entity.User;
import org.crudfeed.data.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
public class ModRepository {

    private final SessionFactory sessionFactory;
    private final UserRepository userRepository;

    public ModRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    public boolean modBanAccount(long userId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int bannedUsers = session.createMutationQuery(
                                "update User u " +
                                        "set banned = true " +
                                        "where u.id = :userId"
                        )
                        .setParameter("userId", userId)
                        .executeUpdate();

                if (bannedUsers == 0) {
                    transaction.rollback();
                    return false;
                }

                session.createMutationQuery(
                                "update Post p " +
                                        "set banned = true " +
                                        "where p.userId = :userId"
                        )
                        .setParameter("userId", userId)
                        .executeUpdate();

                session.createMutationQuery(
                                "update Message m " +
                                        "set banned = true " +
                                        "where m.senderId = :userId "
                        )
                        .setParameter("userId", userId)
                        .executeUpdate();

                transaction.commit();
                return true;
            } catch (Exception e) {
                if (transaction != null && transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                e.printStackTrace();
                return false;
            }
        }
    }

    public boolean modUnbanAccount(long userId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int unbannedUsers = session.createMutationQuery(
                                "update User u " +
                                        "set banned = false " +
                                        "where u.id = :userId"
                        )
                        .setParameter("userId", userId)
                        .executeUpdate();

                if (unbannedUsers == 0) {
                    transaction.rollback();
                    return false;
                }

                session.createMutationQuery(
                                "update Post p " +
                                        "set banned = false " +
                                        "where p.userId = :userId"
                        )
                        .setParameter("userId", userId)
                        .executeUpdate();

                session.createMutationQuery(
                                "update Message m " +
                                        "set banned = false " +
                                        "where m.senderId = :userId "
                        )
                        .setParameter("userId", userId)
                        .executeUpdate();

                transaction.commit();
                return true;
            } catch (Exception e) {
                if (transaction != null && transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                e.printStackTrace();
                return false;
            }
        }
    }

    public boolean modDeleteOrRestore(long targetId, String action) {
        if (targetId <= 0 || action == null) {
            return false;
        }

        String actionLowerCase = action.toLowerCase();
        String hql = switch (actionLowerCase) {
            case "account-delete" -> "update User u set u.deleted = true where u.id = :targetId and u.deleted = false";
            case "post-delete" -> "update Post p set p.deleted = true where p.id = :targetId and p.deleted = false";

            case "account-restore" -> "update User u set u.deleted = false where u.id = :targetId and u.deleted = true";
            case "post-restore" -> "update Post p set p.deleted = false where p.id = :targetId and p.deleted = true";

            default -> null;
        };

        if (hql == null) {
            return false;
        }

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int updatedTarget = session.createMutationQuery(hql)
                        .setParameter("targetId", targetId)
                        .executeUpdate();

                if (updatedTarget == 0) {
                    transaction.rollback();
                    return false;
                }

                if ("account-delete".equals(actionLowerCase)) {
                    User user = session.createQuery(
                                    "from User u where u.id = :targetId and u.deleted = false",
                                    User.class
                            )
                            .setParameter("targetId", targetId)
                            .uniqueResult();

                    if (user == null) {
                        transaction.rollback();
                        return false;
                    }

                    session.createMutationQuery(
                                    "update User u " +
                                            "set u.deleted = true, " +
                                            "u.email = :email, " +
                                            "u.nickname = :nickname, " +
                                            "u.updatedAt = :instant " +
                                            "where u.id = :targetId and u.deleted = false"
                            )
                            .setParameter("targetId", targetId)
                            .setParameter("email", "deleted_" + targetId + "_" + user.getEmail())
                            .setParameter("nickname", "deleted_" + targetId + "_" + user.getNickname())
                            .setParameter("instant", Instant.now())
                            .executeUpdate();

                    session.createMutationQuery(
                                    "update Post p set p.deleted = true where p.userId = :targetId"
                            )
                            .setParameter("targetId", targetId)
                            .executeUpdate();

                    session.createMutationQuery(
                                    "update Message m set m.deleted = true where m.senderId = :targetId"
                            )
                            .setParameter("targetId", targetId)
                            .executeUpdate();

                } else if ("account-restore".equals(actionLowerCase)) {
                    session.createMutationQuery(
                                    "update Post p set p.deleted = false where p.userId = :targetId"
                            )
                            .setParameter("targetId", targetId)
                            .executeUpdate();

                    session.createMutationQuery(
                                    "update Message m set m.deleted = false where m.senderId = :targetId"
                            )
                            .setParameter("targetId", targetId)
                            .executeUpdate();
                }

                transaction.commit();
                return true;
            } catch (Exception e) {
                if (transaction != null && transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                e.printStackTrace();
                return false;
            }
        }
    }

    public ModRoleInfoResponseDto modChangeRoleForAccount(long userId, Role role) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int promotedUsers = session.createMutationQuery(
                                "update User u " +
                                        "set u.role =:role " +
                                        "where u.id =:userId"
                        )
                        .setParameter("role", role)
                        .setParameter("userId", userId)
                        .executeUpdate();

                if (promotedUsers == 0) {
                    transaction.rollback();
                    return null;
                }

                transaction.commit();
                return new ModRoleInfoResponseDto(role);
            } catch (Exception e) {
                if (transaction != null && transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                e.printStackTrace();
                return null;
            }
        }
    }

    public ModShowResponseDto modShow(long targetId) {
        try (Session session = sessionFactory.openSession()) {
            User user = session.createQuery(
                            "from User u where u.id = :targetId",
                            User.class)
                    .setParameter("targetId", targetId)
                    .uniqueResult();

            if (user == null) {
                return null;
            }

                return new ModShowResponseDto(
                        user.getId(),
                        user.getEmail(),
                        user.getNickname(),
                        user.getDisplayName(),
                        user.getBio(),
                        user.getRole(),
                        user.getAvatarUrl(),
                        user.getLastSeen(),
                        user.getCreatedAt(),
                        user.getUpdatedAt(),
                        user.isVerifiedEmail(),
                        user.isBanned(),
                        user.isDeleted()
                        );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
