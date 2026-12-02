package org.crudfeed.data.repository;

import org.crudfeed.protocol.dto.message.ViewMessagesResponseDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.crudfeed.data.entity.Message;
import org.crudfeed.data.util.HibernateUtil;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public class MessageRepository {

    private final SessionFactory sessionFactory;
    private final UserRepository userRepository;

    public MessageRepository(UserRepository userRepository) {
        this.sessionFactory = HibernateUtil.getSessionFactory();
        this.userRepository = userRepository;
    }

    public boolean writeMessage(Message message) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Long exists = session.createQuery(
                                "select count(u.id) " +
                                        "from User u " +
                                        "where u.id = :receiverId " +
                                        "and u.deleted = false " +
                                        "and u.banned = false",
                                Long.class
                        )
                        .setParameter("receiverId", message.getReceiverId())
                        .getSingleResult();

                if (exists == null || exists == 0) {
                    transaction.rollback();
                    return false;
                }

                session.persist(message);
                transaction.commit();
                userRepository.updateLastSeen(message.getSenderId(), Instant.now());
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

    public List<ViewMessagesResponseDto> viewMessages(long senderId, long receiverId) {
        String hql = """
            from Message m 
            where (m.senderId = :sId and m.receiverId = :rId and m.deleted = false) 
               or (m.senderId = :rId and m.receiverId = :sId and m.deleted = false)
            order by m.createdAt asc
            """;

        try (Session session = sessionFactory.openSession()) {
            List<Message> messages = session.createQuery(hql, Message.class)
                    .setParameter("sId", senderId)
                    .setParameter("rId", receiverId)
                    .getResultList();

            return messages.stream()
                    .map(message -> new ViewMessagesResponseDto(
                            message.getId(),
                            message.getSenderId(),
                            message.getReceiverId(),
                            message.getContent(),
                            message.getCreatedAt(),
                            message.getUpdatedAt()
                    ))
                    .toList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public boolean editMessage(long messageId, String content, long senderId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int updatedRows = session.createMutationQuery(
                                "update Message m " +
                                        "set m.content = :content " +
                                        "where m.id = :messageId " +
                                        "and m.senderId = :senderId " +
                                        "and m.deleted = false"
                        )
                        .setParameter("content", content)
                        .setParameter("messageId", messageId)
                        .setParameter("senderId", senderId)
                        .executeUpdate();

                transaction.commit();

                if (updatedRows > 0) {
                    userRepository.updateLastSeen(senderId, Instant.now());
                    return true;
                }

                return false;
            } catch (Exception e) {
                if (transaction != null && transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                e.printStackTrace();
                return false;
            }
        }
    }

    public boolean deleteMessage(long messageId, long senderId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int deletedRows = session.createMutationQuery(
                                "update Message m " +
                                        "set m.deleted = true " +
                                        "where m.id = :messageId and " +
                                        "m.senderId = :senderId and " +
                                        "m.deleted = false"
                        )
                        .setParameter("messageId", messageId)
                        .setParameter("senderId", senderId)
                        .executeUpdate();

                transaction.commit();

                if (deletedRows > 0) {
                    userRepository.updateLastSeen(senderId, Instant.now());
                    return true;
                }

                return false;
            } catch (Exception e) {
                if (transaction != null && transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                e.printStackTrace();
                return false;
            }
        }
    }
}