package fornitore;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.TreeMap;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class FornitoreSing {

    private static FornitoreSing instance = null;
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private ArrayList<Fornitore> al_fornitori = new ArrayList<>();
    private ArrayList<FornitoreProdotto> al_prodotti = new ArrayList<>();

    private FornitoreSing() {
        loadListaFornitori();
        loadDatiProd2Fornitore();
    }

    public static FornitoreSing getInstance() {
        if (instance == null) {
            instance = new FornitoreSing();
        }

        return instance;
    }

    public ArrayList<Fornitore> getListaFornitori() {
        return al_fornitori;
    }

    private void loadListaFornitori() {
        try {
            ConnessionePG con = new ConnessionePG(dbTifas);
            String sql_select = "SELECT * "
                    + "FROM fornitore";
            ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);

            con.close();

            for (TreeMap<String, String> tm : al_res) {
                Fornitore f = new Fornitore();

                f.setNome(tm.get("nome"));
                f.setEmail(tm.getOrDefault("email", ""));
                f.setEmailMSDS(tm.getOrDefault("email_msds", ""));
                f.setCodice(tm.get("codice"));

                al_fornitori.add(f);
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private void loadDatiProd2Fornitore() {
        try {
            ConnessionePG con = new ConnessionePG(dbTifas);
            String sql_select = "SELECT ap.nome, ap.codice, p2f.codice_fornitore "
                    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore p2f "
                    + "WHERE ap.codice = p2f.codice_prodotal_res = {ArrayList@5783}  size = 1to ";
            /*String sql_select = "SELECT ap.nome, ap.codice, ap2f.codice_fornitore " +
                                "FROM archivio_prodotti ap " +
                                "INNER JOIN archivio_prodotti2fornitore ap2f  ON ap.codice = ap2f.codice_prodotto " +
                                "INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice " +
                                " WHERE ap.codice = ap2f.codice_prodotto AND f.attivo = 't' "*/
            ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);

            con.close();

            for (TreeMap<String, String> tm : al_res) {
                String codice = tm.get("ap.codice");
                String nome = tm.get("ap.nome");
                String codice_fornitore = tm.getOrDefault("p2f.codice_fornitore", "");
                FornitoreProdotto fp = new FornitoreProdotto();
                
                fp.setCodiceProdotto(codice);
                fp.setNomeProdotto(nome);
                fp.addFornitore(getFornitoreByCodice(codice_fornitore));

                al_prodotti.add(fp);
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
    }

    public Fornitore getFornitoreByCodice(String codice_fornitore) {
        for (Fornitore f : al_fornitori) {
            if (f.getCodice().equals(codice_fornitore)) {
                return f;
            }
        }

        return null;
    }

    public ArrayList<Fornitore> getFornitoreByCodiceProdotto(String codice_prodotto) {
        for (FornitoreProdotto fp : al_prodotti) {
            if (fp.getCodiceProdotto().equals(codice_prodotto)) {
                return fp.getListaFornitori();
            }
        }

        return null;
    }

    public Fornitore getFornitoreByNome(String nome_fornitore) {
        for (Fornitore f : al_fornitori) {
            if (f.getNome().equals(nome_fornitore)) {
                return f;
            }
        }

        return null;
    }

    public FornitoreProdotto getProdottoByCodici(String s_codice_prodotto, String s_codice_fornitore) {
        for (FornitoreProdotto fp : al_prodotti) {
            if (fp.getCodiceProdotto().equals(s_codice_prodotto) && isFornitorePresente(fp.getListaFornitori(), s_codice_fornitore)) {
                return fp;
            }
        }

        return null;
    }

    private boolean isFornitorePresente(ArrayList<Fornitore> al_for, String codice_fornitore) {
        for (Fornitore f : al_for) {
            if (f.getCodice().equals(codice_fornitore)) {
                return true;
            }
        }

        return false;
    }

}
