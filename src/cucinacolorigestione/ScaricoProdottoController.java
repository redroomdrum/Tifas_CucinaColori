package cucinacolorigestione;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import jfx_table_row.OrdineCreaRicercaTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Logging;
import my.metodi.SwitchDB;
import sing.FornitoreSing;
import sing.ListaProdottiSing;

public class ScaricoProdottoController implements Initializable
{
    private ListaProdottiSing lp = ListaProdottiSing.getIstance();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    private ArrayList<Button> al_btn_lotti = new ArrayList<>();
    
    @FXML
    private TextField jtf_prod;
    @FXML
    private TableView<OrdineCreaRicercaTRow> jt_view;
    @FXML
    private TableColumn<OrdineCreaRicercaTRow, String> colCodice;
    @FXML
    private TableColumn<OrdineCreaRicercaTRow, String> colNome;
    @FXML
    private TableColumn<OrdineCreaRicercaTRow, String> colFornitore;
    @FXML
    private AnchorPane paneSilos;
    @FXML
    private ImageView jb_fine_lotto_silos;
    @FXML
    private Label jl_lotto_silos;
    @FXML
    private AnchorPane paneManuale;
    @FXML
    private ImageView jb_fine_lotto_man;
    @FXML
    private Label jl_lotto_man;
    @FXML
    private AnchorPane paneCisterna;
    @FXML
    private ImageView jb_fine_lotto_cis;
    @FXML
    private Label jl_lotto_cis;
    @FXML
    private AnchorPane paneLottiMag;
    @FXML
    private Button jb_lotto_1;
    @FXML
    private Button jb_lotto_2;
    @FXML
    private Button jb_lotto_3;
    @FXML
    private Button jb_lotto_4;
    @FXML
    private Button jb_lotto_5;
    @FXML
    private Button jb_lotto_6;
    @FXML
    private Button jb_lotto_7;
    @FXML
    private Button jb_lotto_8;
    
    @Override
    public void initialize(URL url, ResourceBundle rb)
    {
	initTable();
	setPermessi();
	initView();
	
	al_btn_lotti.add(jb_lotto_1);
	al_btn_lotti.add(jb_lotto_2);
	al_btn_lotti.add(jb_lotto_3);
	al_btn_lotti.add(jb_lotto_4);
	al_btn_lotti.add(jb_lotto_5);
	al_btn_lotti.add(jb_lotto_6);
	al_btn_lotti.add(jb_lotto_7);
	al_btn_lotti.add(jb_lotto_8);
    }    
    
    private void initTable()
    {
	jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_view.getItems().clear();
	
	colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
	colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
	colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
    }
    
    private void setPermessi()
    {
	UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
	
	if (utente == null && utente.getIdGruppo() != 8 && utente.getIdGruppo() != 9 && 
		utente.getIdGruppo() != 3 && utente.getIdGruppo() != 4)
	{
	    paneSilos.setVisible(false);
	    paneManuale.setVisible(false);
	    paneCisterna.setVisible(false);
	    jb_lotto_1.setDisable(true);
	    jb_lotto_2.setDisable(true);
	    jb_lotto_3.setDisable(true);
	    jb_lotto_4.setDisable(true);
	    jb_lotto_5.setDisable(true);
	    jb_lotto_6.setDisable(true);
	    jb_lotto_7.setDisable(true);
	    jb_lotto_8.setDisable(true);
	}
    }
    
    private void initView()
    {
	paneSilos.setVisible(false);
	paneCisterna.setVisible(false);
	paneManuale.setVisible(false);
	jb_lotto_1.setVisible(false);
	jb_lotto_2.setVisible(false);
	jb_lotto_3.setVisible(false);
	jb_lotto_4.setVisible(false);
	jb_lotto_5.setVisible(false);
	jb_lotto_6.setVisible(false);
	jb_lotto_7.setVisible(false);
	jb_lotto_8.setVisible(false);
    }

    @FXML
    private void jtfProdKeyReleased(KeyEvent event)
    {
	if (!jtf_prod.getText().equals(""))
	    ricercaColorante(jtf_prod.getText().toUpperCase());
    }

    @FXML
    private void jtViewMouseClick(MouseEvent event)
    {
	OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	initView();
	getGiacenza();
	getLottiAttuali();
	setPermessi();
    }

    @FXML
    private void fineLottoSilosBtnClick(MouseEvent event)
    {
	boolean b_res = dialogCreator.showConfirmDialog("", 
		"Sei sicuro di voler dichiarare terminato questo stock del prodotto?", 
		"", "SI", "NO");
	
	if (b_res)
	{
	    setDataFineLotto("Silos", true);
	    getLottiAttuali();
	}
    }

    @FXML
    private void fineLottoManBtnClick(MouseEvent event)
    {
	boolean b_res = dialogCreator.showConfirmDialog("", 
		"Sei sicuro di voler dichiarare terminato questo stock del prodotto?", 
		"", "SI", "NO");
	
	if (b_res)
	{
	    setDataFineLotto("Manuale", true);
	    getLottiAttuali();
	}
    }

    @FXML
    private void fineLottoCisBtnClick(MouseEvent event)
    {
	boolean b_res = dialogCreator.showConfirmDialog("", 
		"Sei sicuro di voler dichiarare terminato questo stock del prodotto?", 
		"", "SI", "NO");
	
	if (b_res)
	{
	    setDataFineLotto("Cisterna", true);
	    getLottiAttuali();
	}
    }

    @FXML
    private void apriLotto(MouseEvent event)
    {
	initView();
	getGiacenza();
	getLottiAttuali();
	setPermessi();
	
	if (((Button)event.getSource()).isVisible())
	    putLotto(((Button)event.getSource()).getText());
    }
    
    private void putLotto(String s_info)
    {
	OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
	if (sel_row == null)
	    return;
	
	String tipo = getTipoCollocazioneProdotto(sel_row.getCodice());
	String nome = sel_row.getCodice() + " - " + sel_row.getNome() + " - " + sel_row.getFornitore();        
        String nome_fornitore = sel_row.getFornitore();
	
	try
	{
	    FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ScaricoProdottoApriLotto.fxml"));	    
	    Parent root = loader.load();
	    ScaricoProdottoApriLottoController controller = loader.getController();
	    
	    controller.initView(s_info, nome, tipo, nome_fornitore);
	    
	    Scene scene = new Scene(root);
	    Stage stage_new = new Stage();
	    
	    stage_new.setScene(scene);
	    stage_new.setResizable(false);
	    stage_new.centerOnScreen();
	    stage_new.showAndWait();
	
	    Stage stage = (Stage)jt_view.getScene().getWindow();

	    stage.close();
	}
	catch (IOException ex)
	{
	    ex.printStackTrace();
	}
    }

    private String getTipoCollocazioneProdotto(String s)
    {
	String codice = s;
	String sql = "SELECT tipo, data_eliminazione_lotto_manuale "
		+ " FROM archivio_prodotti "
		+ " WHERE codice = '" + codice + "'";
	Vector v_par = new Vector();
	v_par.add("tipo");
	v_par.add("data eliminazione");
	
	try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_res = conPG.getResult(sql, v_par);
	    Hashtable ht = (Hashtable) v_res.get(0);

	    String tipo = (String) ht.get("tipo");
	    String data_eliminazione = (String) ht.get("data eliminazione");
	    System.out.println("data:" + data_eliminazione);
	    if (tipo.equals("colorante"))
	    {
		if (data_eliminazione == null || data_eliminazione.equals(""))
		    return "colorante manuale";
		else
		    return "colorante auto";
	    }
	    else
		return "prodotto";
	}
	catch (SQLException e)
	{
	    e.printStackTrace();
	    
	    return null;
	}
    }
    
    private void setDataFineLotto(String collocazione, boolean first)
    {
	OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
	if (sel_row == null)
	    return;
	
	String codice_prodotto = sel_row.getCodice();
	
	try
	{
	    my.metodi.ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);
	    String sql = "UPDATE prodotti_uso_cc pcc3 ";

	    if (first)	    
		sql += "SET data_fine = now() ";	    
	    else	    
		sql += "SET data_fine = data_inserimento + INTERVAL '999 milliseconds' ";	    

	    sql += "WHERE (pcc3.id_prodotto, pcc3.lotto, pcc3.data_inserimento, pcc3.collocazione) = ("
		    + "SELECT pcc1.id_prodotto, pcc1.lotto, pcc1.data_inserimento, pcc1.collocazione "
		    + "FROM prodotti_uso_cc pcc1 "
		    + "WHERE pcc1.id_prodotto = '" + codice_prodotto + "' "
		    + "AND pcc1.collocazione = '" + collocazione + "' "
		    + "AND pcc1.data_inserimento = ("
		    + "SELECT MAX(pcc2.data_inserimento) "
		    + "FROM prodotti_uso_cc pcc2 "
		    + "WHERE pcc2.id_prodotto = '" + codice_prodotto + "' "
		    + "AND pcc2.collocazione = '" + collocazione + "' "
		    + ")"
		    + ")";

	    con.update(sql);
	    con.close();

	    Logging.getInstance("cuc_col").addLogString("Il lotto del colorante "
		    + codice_prodotto + " è stato chiuso manualmente");

	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void ricercaColorante(String s)
    {
	ArrayList<OrdineCreaRicercaTRow> al_row = new ArrayList<>();
	
	Vector v_res = lp.getProdottiRicerca(s, true);
	
	if (v_res.size() >= 0)
	    for (int i = 0; i < v_res.size(); i++)
	    {
		Prodotto p = (Prodotto) v_res.get(i);
		OrdineCreaRicercaTRow row = new OrdineCreaRicercaTRow();
		
		row.setCodice(p.getCodice());
		row.setFornitore(p.getFornitore());
		row.setNome(p.getNome());
		
		al_row.add(row);
	    }
	
	ObservableList<OrdineCreaRicercaTRow> data = FXCollections.observableArrayList(al_row);
	
	jt_view.setItems(data);
    }

    private void getGiacenza()
    {
	OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	try
	{
	    Vector v_par = new Vector();
	    v_par.add("nome");
	    v_par.add("fornitore");
	    v_par.add("codice");
	    v_par.add("lotto");
	    v_par.add("numero_lotti");
	    v_par.add("peso_lotto");

	    String s_col = sel_row.getCodice();
            String codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice();

	    String s_sql = "SELECT ap.nome, f.nome, ap.codice,pm.lotto,pm.numero_lotti,"
		    + " pm.peso_lotto, ap.data_eliminazione_lotto_manuale "
		    + " FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f,"
		    + " fornitore f, prodotti_magazzino pm  "
		    + " WHERE ap.codice = ap2f.codice_prodotto "
		    + " AND ap2f.codice_fornitore = f.codice "
		    + " AND pm.codice_prodotto = ap.codice "
                    + " AND ap2f.codice_fornitore = pm.codice_fornitore "
                    + " AND ap.codice = '" + s_col + "'" 
                    + " AND ap2f.codice_fornitore = '" + codice_fornitore + "'";
	    System.out.println(s_sql);
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_res = conPG.getResult(s_sql, v_par);

	    conPG.close();
	    
	    if (v_res.isEmpty())
		return;

	    for (int i = 0; i < v_res.size(); i++)
	    {
		Hashtable ht = (Hashtable) v_res.get(i);
		Button jb_temp = al_btn_lotti.get(i);
		jb_temp.setVisible(true);

		String s_info = (String) ht.get("lotto") + "  ->    "
			+ (String) ht.get("peso_lotto") + " Kg   x "
			+ (String) ht.get("numero_lotti") + " pz";

		jb_temp.setText(s_info);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void getLottiAttuali()
    {
	OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
	
	if (sel_row == null)
	    return;
	
	try
	{
	    Vector v_par = new Vector();
	    v_par.add("lotto");
	    v_par.add("data ins");

	    String codice_prodotto = sel_row.getCodice();
            String codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(sel_row.getFornitore()).getCodice();
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    
	    String s_man = "";
	    String s_silos = "";
	    String s_cis = "";
	    
	    if (lp.isEliminatoLottoManuale(codice_prodotto) == false)
	    {

		String s_sql_man = "SELECT lotto, data_inserimento "
			+ " FROM prodotti_uso_cc   "
			+ " WHERE collocazione = 'Manuale' and id_prodotto = '" + codice_prodotto + "' "
                        + " AND codice_fornitore = '" + codice_fornitore + "' "
			+ " AND data_fine IS NULL"
			+ " ORDER BY data_inserimento DESC";
		System.out.println(s_sql_man);

		Vector v_res_man = conPG.getResult(s_sql_man, v_par);

		if (!v_res_man.isEmpty())
		{
		    Hashtable ht = (Hashtable) v_res_man.get(0);

		    s_man = "Lotto attuale manuale: " + (String) ht.get("lotto")
			    + " - " + (String) ht.get("data ins");
		    paneManuale.setVisible(true);
		}
		else
		{
		    s_man = "Lotto attuale manuale: n.d.";
		    paneManuale.setVisible(false);
		}
	    }
	    else	    
		s_man = "Lotto attuale manuale: n.d.";

	    String s_sql_silos = "SELECT lotto, data_inserimento "
		    + " from prodotti_uso_cc   "
		    + " where collocazione = 'Silos' and id_prodotto = '"
		    + codice_prodotto + "' "
                    + " AND codice_fornitore = '" + codice_fornitore + "' "
		    + " AND data_fine IS NULL"
		    + " ORDER BY data_inserimento DESC";
	    System.out.println(s_sql_silos);
	    Vector v_res_silos = conPG.getResult(s_sql_silos, v_par);
	    
	    if (!v_res_silos.isEmpty())
	    {
		Hashtable ht_mac = (Hashtable) v_res_silos.get(0);

		s_silos = "Lotto attuale Silos: " + (String) ht_mac.get("lotto")
			+ " - " + (String) ht_mac.get("data ins");
		paneSilos.setVisible(true);
	    }
	    else
	    {
		s_silos = "Lotto attuale Silos: n.d.";
		paneSilos.setVisible(false);
	    }

	    String s_sql_cis = "SELECT lotto, data_inserimento "
		    + " from prodotti_uso_cc   "
		    + " where collocazione = 'Cisterna' and id_prodotto = '"
		    + codice_prodotto + "' "
                    + " AND codice_fornitore = '" + codice_fornitore + "' "
		    + " AND data_fine IS NULL"
		    + " ORDER BY data_inserimento DESC";
	    System.out.println(s_sql_cis);
	    Vector v_res_cis = conPG.getResult(s_sql_cis, v_par);
	    
	    if (!v_res_cis.isEmpty())
	    {
		Hashtable ht_cis = (Hashtable) v_res_cis.get(0);

		s_cis = "Lotto attuale cisterna: " + (String) ht_cis.get("lotto")
			+ " - " + (String) ht_cis.get("data ins");

		paneCisterna.setVisible(true);
	    }
	    else
	    {
		s_cis = "Lotto attuale cisterna: n.d.";
		paneCisterna.setVisible(false);
	    }
	    
	    jl_lotto_cis.setText(s_cis);	    
	    jl_lotto_man.setText(s_man);
	    jl_lotto_silos.setText(s_silos);

	    conPG.close();
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
}