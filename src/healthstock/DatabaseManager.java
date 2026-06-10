package healthstock;

import healthstock.model.*;
import java.sql.*;
import java.util.ArrayList;

public class DatabaseManager {

    private static final String URL  = "jdbc:mysql://localhost:3306/healthstock_db?useSSL=false&serverTimezone=UTC";
    private static final String USR  = "root";
    private static final String PASS = "";

    private static DatabaseManager instance;
    private Connection con;

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    private DatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USR, PASS);
        } catch (Exception e) {
            System.err.println("Database Connection Error: " + e.getMessage());
        }
    }

    //USERS & AUTHENTICATION

    public User authenticate(String login, String mdp) {
        String sql = "SELECT * FROM utilisateurs WHERE login=? AND mdp=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, mdp);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("login"),
                    rs.getString("mdp"),
                    rs.getString("role"),
                    rs.getInt("id_etablissement")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getEtabStatut(int idEtab) {
        String sql = "SELECT statut FROM etablissements WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEtab);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("statut");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Approuvee"; 
    }

    public ArrayList<User> getAllUsers() {
        ArrayList<User> list = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY role";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = new User(
                    rs.getInt("id"),
                    rs.getString("login"),
                    rs.getString("mdp"),
                    rs.getString("role"),
                    rs.getInt("id_etablissement")
                );
                list.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteUser(int id) {
        String sql = "DELETE FROM utilisateurs WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getUserEtabId(int userId) {
        String sql = "SELECT id_etablissement FROM utilisateurs WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id_etablissement");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ETABLISSEMENTS

    public ArrayList<Etablissement> getAllEtablissements() {
        ArrayList<Etablissement> list = new ArrayList<>();
        String sql = "SELECT * FROM etablissements WHERE statut='Approuvee' ORDER BY nom";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Etablissement et = new Etablissement(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("type"),
                    rs.getString("statut")
                );
                list.add(et);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ArrayList<Etablissement> getPendingEtablissements() {
        ArrayList<Etablissement> list = new ArrayList<>();
        String sql = "SELECT * FROM etablissements WHERE statut='En attente' ORDER BY id DESC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Etablissement et = new Etablissement(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("type"),
                    rs.getString("statut")
                );
                list.add(et);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void registerEtablissement(String nom, String type, String login, String mdp) {
        try {
            con.setAutoCommit(false); 
            
            String sqlEtab = "INSERT INTO etablissements (nom, type, statut) VALUES (?, ?, 'En attente')";
            PreparedStatement psEtab = con.prepareStatement(sqlEtab, Statement.RETURN_GENERATED_KEYS);
            psEtab.setString(1, nom);
            psEtab.setString(2, type);
            psEtab.executeUpdate();
            
            ResultSet rs = psEtab.getGeneratedKeys();
            if (rs.next()) {
                int idEtab = rs.getInt(1);
                String sqlUser = "INSERT INTO utilisateurs (login, mdp, role, id_etablissement) VALUES (?, ?, 'Manager', ?)";
                PreparedStatement psUser = con.prepareStatement(sqlUser);
                psUser.setString(1, login);
                psUser.setString(2, mdp);
                psUser.setInt(3, idEtab);
                psUser.executeUpdate();
            }
            con.commit(); 
        } catch (SQLException e) {
            try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        } finally {
            try { con.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public void approuverEtablissement(int id) {
        String sql = "UPDATE etablissements SET statut='Approuvee' WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void rejeterEtablissement(int id) {
        String sql = "UPDATE etablissements SET statut='Rejetee' WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void deleteEtablissement(int id) {
        String sql = "DELETE FROM etablissements WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // PRODUITS

    public ArrayList<Produit> getAllProduits() {
        ArrayList<Produit> list = new ArrayList<>();
        String sql = "SELECT * FROM produits ORDER BY nom";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Produit(rs.getInt("id"), rs.getString("nom"), rs.getString("unite")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Recherche l'identifiant d'un produit par son nom exact.
     * Entree  : Le nom du produit (String).
     * Sortie  : L'id du produit, ou -1 si le produit n'existe pas.
     * Travail : Execute un SELECT WHERE nom = ? sur la table produits.
     */
    public int getIdProduitByName(String nom) {
        String sql = "SELECT id FROM produits WHERE nom = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nom);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public void addProduit(String nom, String unite) {
        String sql = "INSERT INTO produits (nom, unite) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, unite);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateProduit(int id, String nom, String unite) {
        String sql = "UPDATE produits SET nom=?, unite=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, unite);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void deleteProduit(int id) {
        String sql = "DELETE FROM produits WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ── STOCK

    public ArrayList<StockItem> getAllStock() {
        ArrayList<StockItem> list = new ArrayList<>();
        String sql = "SELECT s.*, p.nom as p_nom, e.nom as e_nom FROM stock s " +
                     "JOIN produits p ON s.id_produit = p.id " +
                     "LEFT JOIN etablissements e ON s.id_etablissement = e.id ORDER BY e_nom, p_nom";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StockItem s = new StockItem(
                    rs.getInt("id"), rs.getInt("id_produit"), rs.getString("p_nom"),
                    rs.getInt("quantite"), rs.getInt("id_etablissement"), rs.getString("e_nom")
                );
                list.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Retourne uniquement le stock central du fournisseur (sans les etablissements).
     * Entree  : Aucune.
     * Sortie  : Liste des produits en stock central avec leurs quantites.
     * Travail : Selectionne les lignes de stock ou id_etablissement est NULL.
     */
    public ArrayList<StockItem> getCentralStockList() {
        ArrayList<StockItem> list = new ArrayList<>();
        String sql = "SELECT s.*, p.nom as p_nom FROM stock s " +
                     "JOIN produits p ON s.id_produit = p.id " +
                     "WHERE s.id_etablissement IS NULL ORDER BY p_nom";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StockItem s = new StockItem(
                    rs.getInt("id"), rs.getInt("id_produit"), rs.getString("p_nom"),
                    rs.getInt("quantite"), 0, null
                );
                list.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public ArrayList<StockItem> getStockByEtablissement(int idEtab) {
        ArrayList<StockItem> list = new ArrayList<>();
        String sql = "SELECT s.*, p.nom as p_nom, e.nom as e_nom FROM stock s " +
                     "JOIN produits p ON s.id_produit = p.id " +
                     "JOIN etablissements e ON s.id_etablissement = e.id " +
                     "WHERE s.id_etablissement = ? ORDER BY p_nom";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEtab);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                StockItem s = new StockItem(
                    rs.getInt("id"), rs.getInt("id_produit"), rs.getString("p_nom"),
                    rs.getInt("quantite"), rs.getInt("id_etablissement"), rs.getString("e_nom")
                );
                list.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getCentralStock(int idProd) {
        String sql = "SELECT quantite FROM stock WHERE id_produit=? AND id_etablissement IS NULL";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProd);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("quantite");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public void addQuantiteStock(int idProd, int qte) {
        try {
            String checkSql = "SELECT id FROM stock WHERE id_produit=? AND id_etablissement IS NULL";
            PreparedStatement psCheck = con.prepareStatement(checkSql);
            psCheck.setInt(1, idProd);
            ResultSet rs = psCheck.executeQuery();
            
            if (rs.next()) {
                String updSql = "UPDATE stock SET quantite = quantite + ? WHERE id=?";
                PreparedStatement psUpd = con.prepareStatement(updSql);
                psUpd.setInt(1, qte);
                psUpd.setInt(2, rs.getInt("id"));
                psUpd.executeUpdate();
            } else {
                String insSql = "INSERT INTO stock (id_produit, id_etablissement, quantite) VALUES (?, NULL, ?)";
                PreparedStatement psIns = con.prepareStatement(insSql);
                psIns.setInt(1, idProd);
                psIns.setInt(2, qte);
                psIns.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int addQuantiteStockByName(String nomProduit, int qte) {
        String sql = "SELECT id FROM produits WHERE nom=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nomProduit);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                addQuantiteStock(rs.getInt("id"), qte);
                return 1;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    //DEMANDES

    public ArrayList<Demande> getDemandesByManager(int idManager) {
        ArrayList<Demande> list = new ArrayList<>();
        String sql = "SELECT d.*, p.nom as p_nom, u.login as m_login FROM demandes d " +
                     "JOIN produits p ON d.id_produit = p.id " +
                     "JOIN utilisateurs u ON d.id_manager = u.id " +
                     "WHERE d.id_manager = ? ORDER BY d.date_demande DESC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idManager);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Demande d = new Demande(
                    rs.getInt("id"), rs.getInt("id_manager"), rs.getString("m_login"),
                    rs.getInt("id_produit"), rs.getString("p_nom"), rs.getInt("quantite"),
                    rs.getString("statut"), rs.getString("raison")
                );
                list.add(d);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public ArrayList<Demande> getPendingDemandes() {
        ArrayList<Demande> list = new ArrayList<>();
        String sql = "SELECT d.*, p.nom as p_nom, u.login as m_login FROM demandes d " +
                     "JOIN produits p ON d.id_produit = p.id " +
                     "JOIN utilisateurs u ON d.id_manager = u.id " +
                     "WHERE d.statut = 'En attente' ORDER BY d.date_demande ASC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Demande d = new Demande(
                    rs.getInt("id"), rs.getInt("id_manager"), rs.getString("m_login"),
                    rs.getInt("id_produit"), rs.getString("p_nom"), rs.getInt("quantite"),
                    rs.getString("statut"), rs.getString("raison")
                );
                list.add(d);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Retourne toutes les demandes (En attente, Approuvee, Rejetee).
     * Entree  : Aucune.
     * Sortie  : Liste complete de toutes les demandes.
     * Travail : Execute une requete SELECT sans filtre sur le statut.
     */
    public ArrayList<Demande> getAllDemandes() {
        ArrayList<Demande> list = new ArrayList<>();
        String sql = "SELECT d.*, p.nom as p_nom, u.login as m_login FROM demandes d " +
                     "JOIN produits p ON d.id_produit = p.id " +
                     "JOIN utilisateurs u ON d.id_manager = u.id " +
                     "ORDER BY CASE d.statut WHEN 'En attente' THEN 0 ELSE 1 END, d.date_demande DESC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Demande d = new Demande(
                    rs.getInt("id"), rs.getInt("id_manager"), rs.getString("m_login"),
                    rs.getInt("id_produit"), rs.getString("p_nom"), rs.getInt("quantite"),
                    rs.getString("statut"), rs.getString("raison")
                );
                list.add(d);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public void addDemande(int idManager, int idProd, int qte) {
        String sql = "INSERT INTO demandes (id_manager, id_produit, quantite) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idManager);
            ps.setInt(2, idProd);
            ps.setInt(3, qte);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void approuverDemande(int idDemande, int idProd, int qte, int idEtab) {
        try {
            con.setAutoCommit(false);
            String sqlSub = "UPDATE stock SET quantite = quantite - ? WHERE id_produit=? AND id_etablissement IS NULL";
            PreparedStatement psSub = con.prepareStatement(sqlSub);
            psSub.setInt(1, qte);
            psSub.setInt(2, idProd);
            psSub.executeUpdate();

            String sqlCheck = "SELECT id FROM stock WHERE id_produit=? AND id_etablissement=?";
            PreparedStatement psCheck = con.prepareStatement(sqlCheck);
            psCheck.setInt(1, idProd);
            psCheck.setInt(2, idEtab);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                String sqlAdd = "UPDATE stock SET quantite = quantite + ? WHERE id=?";
                PreparedStatement psAdd = con.prepareStatement(sqlAdd);
                psAdd.setInt(1, qte);
                psAdd.setInt(2, rs.getInt("id"));
                psAdd.executeUpdate();
            } else {
                String sqlIns = "INSERT INTO stock (id_produit, id_etablissement, quantite) VALUES (?, ?, ?)";
                PreparedStatement psIns = con.prepareStatement(sqlIns);
                psIns.setInt(1, idProd);
                psIns.setInt(2, idEtab);
                psIns.setInt(3, qte);
                psIns.executeUpdate();
            }

            String sqlDone = "UPDATE demandes SET statut='Approuvee' WHERE id=?";
            PreparedStatement psDone = con.prepareStatement(sqlDone);
            psDone.setInt(1, idDemande);
            psDone.executeUpdate();
            con.commit();
        } catch (SQLException e) {
            try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        } finally {
            try { con.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public void rejeterDemande(int id, String raison) {
        String sql = "UPDATE demandes SET statut='Rejetee', raison=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, raison);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
