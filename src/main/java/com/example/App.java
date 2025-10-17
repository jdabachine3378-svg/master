package com.example;

import com.example.entities.equipement;
import com.example.entities.reservations;
import com.example.entities.salles;
import com.example.entities.utilisateurs;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;

public class App {
    public static void main(String[] args) {
        // Création de l'EntityManagerFactory
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("gestion-reservations");

        try {
            // Test des relations et des opérations en cascade
            System.out.println("\n=== Test des relations et des opérations en cascade ===");
            testRelationsEtCascade(emf);

            // Test de la suppression orpheline
            System.out.println("\n=== Test de la suppression orpheline ===");
            testSuppressionOrpheline(emf);

            // Test de la relation ManyToMany avec Équipement
            System.out.println("\n=== Test de la relation ManyToMany avec Équipement ===");
            testRelationManyToMany(emf);

        } finally {
            // Fermeture de l'EntityManagerFactory
            emf.close();
        }
    }

    private static <salles> void testRelationsEtCascade(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Création des entités
            System.out.println("Création des entités...");

            // Création d'un utilisateur
            Utilisateur utilisateur = new Utilisateur("Dupont", "Jean", "jean.dupont@example.com");

            // Création d'une salle
            salles salles = new Salles("salle A101", 30);
            salles.setDescription("Salle de réunion équipée d'un projecteur");

            // Création d'une réservation
            Reservations reservations = new Reservations(
                    LocalDateTime.now().plusDays(1),
                    LocalDateTime.now().plusDays(1).plusHours(2),
                    "Réunion d'équipe"
            );

            // Établissement des relations
            utilisateurs.addreservations(reservations);
            salles.addreservations(reservations);

            // Persistance de l'utilisateur avec cascade sur la réservation
            em.persist(utilisateurs);
            em.persist(salles);

            em.getTransaction().commit();
            System.out.println("Entités créées et liées avec succès !");

            // Vérification des entités persistées
            em.clear(); // Vider le contexte de persistance

            System.out.println("\nVérification des entités persistées :");
            Utilisateurs utilisateursPersiste = em.find(Utilisateurs.class, utilisateurs.getId());
            System.out.println("Utilisateurs : " + utilisateursPersiste);
            System.out.println("Nombre de réservations : " + utilisateursPersiste.getReservations().size());

            Salles sallesPersistee = em.find(Salles.class, salles.getId());
            System.out.println("Salles : " + sallesPersistee);
            System.out.println("Nombre de réservations : " + sallesPersistee.getreservations().size());

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private static void testSuppressionOrpheline(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            // Création d'un utilisateur avec des réservations
            em.getTransaction().begin();

            Utilisateur utilisateur = new Utilisateur("Martin", "Sophie", "sophie.martin@example.com");

            Salles salle1 = new salles("salle B102", 20);
            em.persist(salle1);

            Salles salle2 = new salles("salle C103", 15);
            em.persist(salle2);

            // Création de deux réservations
            reservations reservation1 = new reservations(
                    LocalDateTime.now().plusDays(2),
                    LocalDateTime.now().plusDays(2).plusHours(1),
                    "Entretien"
            );

            Reservations reservation2 = new reservations(
                    LocalDateTime.now().plusDays(3),
                    LocalDateTime.now().plusDays(3).plusHours(2),
                    "Formation"
            );

            // Établissement des relations
            utilisateurs.addReservation(reservation1);
            utilisateurs.addReservation(reservation2);
            salle1.addReservation(reservation1);
            salle2.addReservation(reservation2);

            em.persist(utilisateurs);

            em.getTransaction().commit();
            System.out.println("Utilisateur avec deux réservations créé !");

            // Suppression d'une réservation (test de la suppression orpheline)
            em.getTransaction().begin();

            Utilisateurs utilisateursAModifier = em.find(utilisateurs.class, utilisateurs.getId());
            System.out.println("Nombre de réservations avant suppression : " + utilisateursAModifier.getreservations().size());

            // Suppression de la première réservation (sera supprimée grâce à orphanRemoval=true)
            reservations reservationASupprimer = utilisateursAModifier.getreservations().get(0);
            utilisateurAModifier.removeReservation(reservationASupprimer);

            em.getTransaction().commit();

            // Vérification de la suppression
            em.clear();
            Utilisateur utilisateurApresModification = em.find(Utilisateur.class, utilisateur.getId());
            System.out.println("Nombre de réservations après suppression : " + utilisateurApresModification.getReservations().size());

            // Vérification que la réservation a bien été supprimée de la base de données
            Long reservationId = reservationASupprimer.getId();
            Reservation reservationSupprimee = em.find(reservations.class, reservationId);
            System.out.println("La réservation existe-t-elle encore ? " + (reservationSupprimee != null));

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private static void testRelationManyToMany(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Création des équipements
            equipements projecteur = new equipements("Projecteur", "Projecteur HD");
            equipements ecran = new equipements("Écran interactif", "Écran tactile 65 pouces");
            equipements visioconference = new equipements("Système de visioconférence", "Système complet avec caméra HD");

            // Création des salles
            salles sallesReunion = new salles("Salle de réunion D104", 25);
            salles sallesFormation = new salles("Salle de formation E205", 40);

            // Ajout des équipements aux salles
            salleReunion.addEquipement(projecteur);
            salleReunion.addEquipement(visioconference);

            sallesFormation.addEquipement(projecteur);
            sallesFormation.addEquipement(ecran);

            // Persistance des salles (les équipements sont persistés en cascade)
            em.persist(salleReunion);
            em.persist(sallesFormation);

            em.getTransaction().commit();
            System.out.println("salles et équipements créés avec succès !");

            // Vérification des relations
            em.clear();

            System.out.println("\nVérification des relations ManyToMany :");

            // Récupération des salles
            salles salleReunionPersistee = em.find(salles.class, sallesReunion.getId());
            System.out.println("salles : " + salleReunionPersistee.getNom());
            System.out.println("equipements :");
            for (equipements equipements : salleReunionPersistee.getEquipements()) {
                System.out.println("- " + equipements.getNom());
            }

            salles salleFormationPersistee = em.find(salles.class, sallesFormation.getId());
            System.out.println("\nSalles : " + salleFormationPersistee.getNom());
            System.out.println("equipements :");
            for (equipement equipement : salleFormationPersistee.getEquipements()) {
                System.out.println("- " + equipement.getNom());
            }

            // Récupération d'un équipement et affichage des salles associées
            Equipements projecteurPersiste = em.createQuery(
                            "SELECT e FROM equipements e WHERE e.nom = :nom", equipements.class)
                    .setParameter("nom", "Projecteur")
                    .getSingleResult();

            System.out.println("\nequipement : " + projecteurPersiste.getNom());
            System.out.println("salles équipées :");
            for (salles salles : projecteurPersiste.getSalles()) {
                System.out.println("- " + salles.getNom());
            }

            // Test de suppression d'un équipement d'une salle
            em.getTransaction().begin();

            salleReunionPersistee.removeequipements(projecteurPersiste);

            em.getTransaction().commit();

            // Vérification après suppression
            em.clear();

            Salle salleApresModification = em.find(Salle.class, salleReunion.getId());
            System.out.println("\nSalle après suppression d'un équipement : " + salleApresModification.getNom());
            System.out.println("equipements restants :");
            for (equipements equipements : salleApresModification.getequipements()) {
                System.out.println("- " + equipements.getNom());
            }

            // Vérification que l'équipement existe toujours
            equipements projecteurApresModification = em.find(equipements.class, projecteurPersiste.getId());
            System.out.println("\nL'équipements existe-t-il encore ? " + (projecteurApresModification != null));

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}