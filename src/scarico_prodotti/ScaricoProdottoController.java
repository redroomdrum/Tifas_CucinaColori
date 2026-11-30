package scarico_prodotti;

import cucinacolorigestione.CucinaColoriGestione;
import cucinacolorigestione.beans.Prodotto;
import fornitore.beans.Fornitore;
import info_prod.beans.StoricoApertureDati;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import jfx_table_row.OrdineCreaRicercaTRow;
import jfx_table_row.StoricoApertureTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import sing.FornitoreSing;
import sing.ListaProdottiSing;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

public class ScaricoProdottoController implements Initializable
{
	private final ListaProdottiSing lp = ListaProdottiSing.getInstance();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final ArrayList<Button> al_btn_lotti = new ArrayList<>();
	private final Metodi metodi = new Metodi();
	private final String BK_GREEN = "#00BA65";
	private final NetLogger netLogger = NetLogger.getInstance();
	private boolean isForReso = false;
	private TreeMap<String, String> tm_dati_reso = null;
	private ArrayList<StoricoApertureDati> al_dati = new ArrayList<>();
	private DateFunction dateFunction = DateFunction.getInstance();
	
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
	private TableView<StoricoApertureTRow> jt_storico;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colLotto;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colPosizione;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colKgAperti;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colUtente;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colDataApertura;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colDataFine;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colUtenteCarica;
	
	
	@FXML
	private AnchorPane paneSilos;
	@FXML
	private AnchorPane paneAperMag;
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
		setPermessiTable();
		
		al_btn_lotti.add(jb_lotto_1);
		al_btn_lotti.add(jb_lotto_2);
		al_btn_lotti.add(jb_lotto_3);
		al_btn_lotti.add(jb_lotto_4);
		al_btn_lotti.add(jb_lotto_5);
		al_btn_lotti.add(jb_lotto_6);
		al_btn_lotti.add(jb_lotto_7);
		al_btn_lotti.add(jb_lotto_8);
	}
	
	public void selColorante(String codice)
	{
		jtf_prod.setText(codice);
		
		ricercaColorante(jtf_prod.getText().toUpperCase());
		
		if (jt_view.getItems().size() == 1)
		{
			jt_view.getSelectionModel().select(0);
			jtViewMouseClick(null);
		}
	}
	
	public void setForReso(boolean isForReso)
	{
		this.isForReso = isForReso;
		jb_fine_lotto_cis.setDisable(true);
		jb_fine_lotto_man.setDisable(true);
		jb_fine_lotto_silos.setDisable(true);
	}
	
	public TreeMap<String, String> getDatiReso()
	{
		return tm_dati_reso;
	}
	
	private void initTable()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		
		jt_storico.getItems().clear();
		jt_storico.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		
		colLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colPosizione.setCellValueFactory(new PropertyValueFactory<>("collocazione"));
		colKgAperti.setCellValueFactory(new PropertyValueFactory<>("kgAperti"));
		colUtente.setCellValueFactory(new PropertyValueFactory<>("utente"));
		colUtenteCarica.setCellValueFactory(new PropertyValueFactory<>("utenteCarica"));
		colDataApertura.setCellValueFactory(new PropertyValueFactory<>("dataApertura"));
		colDataFine.setCellValueFactory(new PropertyValueFactory<>("dataFine"));
		
	}
	
	private void setPermessi()
	{
		UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
		
		if (utente.getIdGruppo() == 6 || utente.getIdGruppo() == 7)
		{
			jb_fine_lotto_silos.setVisible(false);
			jb_fine_lotto_man.setVisible(false);
			jb_fine_lotto_cis.setVisible(false);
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
	private void setPermessiTable()
	{
		UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
		
		if (utente.getIdGruppo() == 1 || utente.getIdGruppo() == 3 || utente.getIdGruppo() == 4)
		{
			jt_storico.setVisible(true);
		}else{
			jt_storico.setVisible(false);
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
		
		jb_lotto_1.setStyle("");
		jb_lotto_2.setStyle("");
		jb_lotto_3.setStyle("");
		jb_lotto_4.setStyle("");
		jb_lotto_5.setStyle("");
		jb_lotto_6.setStyle("");
		jb_lotto_7.setStyle("");
		jb_lotto_8.setStyle("");
		
	}
	
	@FXML
	private void jtfProdKeyReleased(KeyEvent event)
	{
		if (!jtf_prod.getText().isEmpty())
		{
			ricercaColorante(jtf_prod.getText().toUpperCase());
			initView();
		}
	}
	
	@FXML
	private void jtViewMouseClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		initView();
		getLottiAttuali();
		getLottiStorico();
		popolaTableDati();
		getGiacenza();
		setPermessi();
		setPermessiTable();
	}
	
	private void setFineLotto(String posizione)
	{
		boolean b_res = DialogCreator.showConfirmDialog("",
				"Sei sicuro di voler dichiarare terminato questo stock del prodotto?",
				"", "SI", "NO");
		
		if (b_res)
		{
			setDataFineLotto(posizione);
			getLottiAttuali();
		}
	}
	
	@FXML
	private void fineLottoSilosBtnClick(MouseEvent event)
	{
		setFineLotto("Silos");
	}
	
	@FXML
	private void fineLottoManBtnClick(MouseEvent event)
	{
		setFineLotto("Manuale");
	}
	
	@FXML
	private void fineLottoCisBtnClick(MouseEvent event)
	{
		setFineLotto("Cisterna");
	}
	
	@FXML
	private void apriLotto(MouseEvent event)
	{
		Button btn = (Button)event.getSource();
		
		if (!btn.isVisible())
			return;
		
		if (isForReso)
		{
			Fornitore fornitore = FornitoreSing.getInstance(false).getFornitoreByNome(jt_view.getSelectionModel().getSelectedItem().getFornitore());
			
			if (fornitore == null)
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il fornitore del prodotto selezionato non è stato trovato",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			tm_dati_reso = new TreeMap<>();
			
			tm_dati_reso.put("codice_prodotto", jt_view.getSelectionModel().getSelectedItem().getCodice());
			tm_dati_reso.put("codice_fornitore", fornitore.getCodice());
			tm_dati_reso.put("lotto", btn.getText().split("->")[0].trim());
			
			((Stage)btn.getScene().getWindow()).close();
			
			return;
		}
		else if (!btn.getStyle().contains(BK_GREEN))
		{
			boolean trovato = false;
			
			for (Button button : al_btn_lotti)
				if (button.getStyle().contains(BK_GREEN))
				{
					trovato = true;
					
					break;
				}
			
			if (trovato)
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il lotto attualmente in uso ha ancora delle scatole in giacenza.\n" +
								"Aprire una scatola dello stesso lotto in uso.", "", Alert.AlertType.WARNING);
				
				return;
			}
			
		}
		
		putLotto(btn.getText());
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
			
			initView();
			jt_view.getSelectionModel().select(jt_view.getSelectionModel().getSelectedItem());
			jtViewMouseClick(null);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo putLotto in ScaricoProdottoController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ScaricoProdottoApriLotto.fxml");
		}
	}
	
	private String getTipoCollocazioneProdotto(String s)
	{
		String sql = "SELECT tipo, data_eliminazione_lotto_manuale "
				+ " FROM archivio_prodotti "
				+ " WHERE codice = '" + s + "'";
		
		try
		{
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = conPG.getResultAlTm(sql);
			
			conPG.close();
			
			if (al_res.isEmpty())
				return null;
			
			String tipo = al_res.get(0).get("tipo");
			String data_eliminazione = al_res.get(0).get("data_eliminazione_lotto_manuale");
			
			if (tipo.equals("colorante"))
			{
				if (data_eliminazione == null || data_eliminazione.equals(""))
					return "colorante manuale";
				else
					return "colorante auto";
			}
			
			return "prodotto";
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getTipoCollocazioneProdotto in ScaricoProdottoController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql);
			
			return null;
		}
	}
	
	private void setDataFineLotto(String collocazione)
	{
		OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		String codice_prodotto = sel_row.getCodice();
		String sql = "UPDATE prodotti_uso_cc pcc3 "
				+ "SET data_fine = now() "
				+ "WHERE (pcc3.id_prodotto, pcc3.lotto, pcc3.data_inserimento, pcc3.collocazione) = ("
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
		
		try
		{
			my.metodi.ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);
			
			con.update(sql);
			con.close();
			
			netLogger.addLogString("Il lotto del colorante " + codice_prodotto + " è stato chiuso manualmente");
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo setDataFineLotto in ScaricoProdottoController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql);
		}
	}
	
	private void ricercaColorante(String s)
	{
		ArrayList<OrdineCreaRicercaTRow> al_row = new ArrayList<>();
		// MG  archivio_prodotti2fornitore   
		ArrayList<Prodotto> v_res = lp.getProdottiRicerca(s, true, true);
		
		if (!v_res.isEmpty())
			for (Prodotto p : v_res)
			{
				OrdineCreaRicercaTRow row = new OrdineCreaRicercaTRow();
				
				row.setCodice(p.getCodice());
				row.setFornitore(p.getFornitore());
				row.setNome(p.getNome());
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
		
		String s_col = sel_row.getCodice();
		String codice_fornitore = FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice();
		String s_sql = "SELECT ap.nome, f.nome, ap.codice, pm.lotto, pm.numero_lotti,"
				+ " pm.peso_lotto, ap.data_eliminazione_lotto_manuale "
				+ " FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, "
				+ " fornitore f, prodotti_magazzino pm  "
				+ " WHERE ap.codice = ap2f.codice_prodotto "
				+ " AND ap2f.codice_fornitore = f.codice "
				+ " AND pm.codice_prodotto = ap.codice "
				+ " AND ap2f.codice_fornitore = pm.codice_fornitore "
				+ " AND ap.codice = '" + s_col + "'"
				+ " AND ap2f.codice_fornitore = '" + codice_fornitore + "'"
				// MG  archivio_prodotti2fornitore   
				+ " AND ap2f.attivo = 't'";
		
		try
		{
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = conPG.getResultAlTm(s_sql);
			
			conPG.close();
			
			if (al_res.isEmpty())
				return;
			
			for (int i = 0; i < al_res.size(); i++)
			{
				TreeMap<String, String> tm_res = al_res.get(i);
				Button jb_temp = al_btn_lotti.get(i);
				
				jb_temp.setVisible(true);
				
				String s_info = tm_res.get("pm.lotto") + "  ->  " + metodi.approssima(Double.parseDouble(tm_res.get("pm.peso_lotto")), 2) + " Kg x "
						+ tm_res.get("pm.numero_lotti") + " pz";
				String lotto_attuale_man = jl_lotto_man.getText();
				String lotto_attuale_silos = jl_lotto_silos.getText();
				String lotto_attuale_cis = jl_lotto_cis.getText();
				
				if (lotto_attuale_man.contains("n.d."))
					lotto_attuale_man = null;
				else
					lotto_attuale_man = lotto_attuale_man.replace("Lotto attuale manuale: ", "").split(" - ")[0].trim();
				
				if (lotto_attuale_silos.contains("n.d."))
					lotto_attuale_silos = null;
				else
					lotto_attuale_silos = lotto_attuale_silos.replace("Lotto attuale silos: ", "").split(" - ")[0].trim();
				
				if (lotto_attuale_cis.contains("n.d."))
					lotto_attuale_cis = null;
				else
					lotto_attuale_cis = lotto_attuale_cis.replace("Lotto attuale cisterna: ", "").split(" - ")[0].trim();
				
				String lotto_curr = tm_res.get("pm.lotto");
				
				if ((lotto_attuale_man != null && !lotto_attuale_man.isEmpty() && lotto_attuale_man.equals(lotto_curr)) ||
						(lotto_attuale_silos != null && !lotto_attuale_silos.isEmpty() && lotto_attuale_silos.equals(lotto_curr)) ||
						(lotto_attuale_cis != null && !lotto_attuale_cis.isEmpty() && lotto_attuale_cis.equals(lotto_curr)))
					jb_temp.setStyle("-fx-background-color: " + BK_GREEN + ";");
				
				jb_temp.setText(s_info);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getGiacenza in ScaricoProdottoController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, s_sql);
		}
	}
	
	private void getLottiAttuali()
	{
		OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		try
		{
			String codice_prodotto = sel_row.getCodice();
			String codice_fornitore = FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice();
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			
			String s_man = "";
			String s_silos = "";
			String s_cis = "";
			
			if (!lp.isEliminatoLottoManuale(codice_prodotto))
			{
				String s_sql_man = "SELECT lotto, data_inserimento "
						+ " FROM prodotti_uso_cc   "
						+ " WHERE collocazione = 'Manuale' and id_prodotto = '" + codice_prodotto + "' "
						+ " AND codice_fornitore = '" + codice_fornitore + "' "
						+ " AND data_fine IS NULL"
						+ " ORDER BY data_inserimento DESC";
				ArrayList<TreeMap<String, String>> v_res_man = conPG.getResultAlTm(s_sql_man);
				
				if (!v_res_man.isEmpty())
				{
					TreeMap<String, String> ht = v_res_man.get(0);
					
					s_man = "Lotto attuale manuale: " + ht.get("lotto")
							+ " - " + ht.get("data_inserimento").split("\\.")[0];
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
			
			/*String s_sql_silos = "SELECT lotto, data_inserimento "
					+ " FROM prodotti_uso_cc   "
					+ " WHERE collocazione = 'Silos' and id_prodotto = '"
					+ codice_prodotto + "' "
					+ " AND codice_fornitore = '" + codice_fornitore + "' "
					+ " AND data_fine IS NULL"
					+ " ORDER BY data_inserimento DESC";*/
			String s_sql_silos = "SELECT cc.lotto, cc.data_inserimento  , ap.id_progr_cc , cc.utente_carica "
								 + "FROM prodotti_uso_cc cc "
			                     + "INNER JOIN archivio_prodotti ap on ( ap.codice = id_prodotto) "
								 + " WHERE collocazione = 'Silos' and id_prodotto = '"
								 + codice_prodotto + "' "
								 + " AND codice_fornitore = '" + codice_fornitore + "' "
								 + " AND data_fine IS NULL"
								 + " ORDER BY cc.data_inserimento DESC";
			
			ArrayList<TreeMap<String, String>> v_res_silos = conPG.getResultAlTm(s_sql_silos);

			
			if (!v_res_silos.isEmpty())
			{
				TreeMap<String, String> ht_mac = v_res_silos.get(0);
				
				s_silos = "Lotto attuale silos: " + ht_mac.get("cc.lotto")
						+ " - " + ht_mac.get("cc.data_inserimento").split("\\.")[0]
						+ " - SILOS N° " +  ht_mac.get("ap.id_progr_cc")  ;
				if(ht_mac.get("cc.utente_carica") != null ){
					s_silos = s_silos +" - caricato da: " +  ht_mac.get("cc.utente_carica");
				}
				paneSilos.setVisible(true);
			}
			else
			{
				s_silos = "Lotto attuale silos: n.d.";
				paneSilos.setVisible(false);
			}
			
			String s_sql_cis = "SELECT lotto, data_inserimento "
					+ " FROM prodotti_uso_cc   "
					+ " WHERE collocazione = 'Cisterna' and id_prodotto = '"
					+ codice_prodotto + "' "
					+ " AND codice_fornitore = '" + codice_fornitore + "' "
					+ " AND data_fine IS NULL"
					+ " ORDER BY data_inserimento DESC";
			ArrayList<TreeMap<String, String>> v_res_cis = conPG.getResultAlTm(s_sql_cis);
			
			if (!v_res_cis.isEmpty())
			{
				TreeMap<String, String> ht_cis = v_res_cis.get(0);
				
				s_cis = "Lotto attuale cisterna: " + ht_cis.get("lotto")
						+ " - " + ht_cis.get("data_inserimento").split("\\.")[0];
				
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
			netLogger.addLogString("Errore nel metodo getLottiAttuali in ScaricoProdottoController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
		}
	}
	
	private void getLottiStorico()
	{
	
		OrdineCreaRicercaTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		String codice_prodotto = sel_row.getCodice();
		String codice_fornitore = FornitoreSing.getInstance(false).getFornitoreByNome(sel_row.getFornitore()).getCodice();
		
		String sql_select = "SELECT lotto, collocazione, peso_lotto, data_inserimento, data_fine, utente, utente_carica " +
				"FROM prodotti_uso_cc " +
				"WHERE id_prodotto = '" + codice_prodotto + "' " +
				"AND codice_fornitore = '" + codice_fornitore + "' " +
				"ORDER BY data_inserimento DESC";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
			{
				TreeMap<String, ArrayList<StoricoApertureDati>> tm_temp = new TreeMap<>();
				String curr_check = "";
				
				for (TreeMap<String, String> tm_res : al_res)
				{
					String lotto = tm_res.get("lotto");
					String collocazione = tm_res.get("collocazione");
					String data_inserimento = tm_res.get("data_inserimento");
					String map_key = lotto + ";" + collocazione + ";" + data_inserimento;
					boolean replace = false;
					StoricoApertureDati storicoApertureDati = new StoricoApertureDati();
					
					if (curr_check.equals(map_key))
					{
						replace = true;
						
						storicoApertureDati = tm_temp.get(map_key) == null || tm_temp.get(map_key).isEmpty() ?
								new StoricoApertureDati() :
								tm_temp.get(map_key).get(tm_temp.get(map_key).size() - 1);
					}
					
					storicoApertureDati.setLotto(lotto);
					storicoApertureDati.setCollocazione(collocazione);
					storicoApertureDati.addKgAperti(metodi.approssimaDouble(Double.parseDouble(tm_res.get("peso_lotto")), 2));
					
					if (tm_res.get("utente") != null){
						storicoApertureDati.setUtente(tm_res.get("utente"));
					}
					if (tm_res.get("utente_carica") != null){
						storicoApertureDati.setUtenteCarica(tm_res.get("utente_carica"));
					}
					
					
					
					if (tm_res.get("data_inserimento") != null)
					{
						LocalDateTime ld_ins = dateFunction.string2LocalDateTime(tm_res.get("data_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
						
						if (storicoApertureDati.getDataApertura() == null || storicoApertureDati.getDataApertura().isAfter(ld_ins))
							storicoApertureDati.setDataApertura(ld_ins);
					}
					
					if (tm_res.get("data_fine") != null)
					{
						LocalDateTime ld_fine = dateFunction.string2LocalDateTime(tm_res.get("data_fine").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
						
						if (storicoApertureDati.getDataFine() == null || storicoApertureDati.getDataFine().isBefore(ld_fine))
							storicoApertureDati.setDataFine(ld_fine);
					}
					else
						storicoApertureDati.setDataFine(null);
					
					curr_check = map_key;
					
					ArrayList<StoricoApertureDati> al_add = tm_temp.getOrDefault(map_key, new ArrayList<>());
					
					if (replace)
						if (!al_add.isEmpty())
							al_add.remove(al_add.size() - 1);
					
					al_add.add(storicoApertureDati);
					
					tm_temp.put(map_key, al_add);
				}
				
				al_dati = new ArrayList<>();
				
				for (Map.Entry<String, ArrayList<StoricoApertureDati>> entry : tm_temp.entrySet())
					al_dati.addAll(entry.getValue());
				
			}else{
				al_dati = new ArrayList<>();
			}
			
			al_dati.sort(Comparator.comparing(StoricoApertureDati::getDataApertura).reversed());
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo loadDati in StoricoApertureController");
			NetLogger.getInstance().addExceptionLogString(LogType.SQL_EXC, e, sql_select);
		}
	}
	
	private void popolaTableDati()
	{
		ArrayList<StoricoApertureTRow> al_data = new ArrayList<>();
		
		for (StoricoApertureDati sad : al_dati)
		{
			StoricoApertureTRow sadtr = new StoricoApertureTRow();
			
			sadtr.setLotto(sad.getLotto());
			sadtr.setCollocazione(sad.getCollocazione());
			sadtr.setKgAperti(Double.toString(metodi.approssimaDouble(sad.getKgAperti(), 2)));
			sadtr.setUtente(sad.getUtente());
			sadtr.setUtenteCarica(sad.getUtenteCarica());
			sadtr.setDataApertura(dateFunction.localDateTime2String(sad.getDataApertura(), "dd-MM-yyyy HH:mm:ss"));
			sadtr.setDataFine(dateFunction.localDateTime2String(sad.getDataFine(), "dd-MM-yyyy HH:mm:ss"));
			
			al_data.add(sadtr);
		}
		
		jt_storico.setItems(FXCollections.observableArrayList(al_data));
	}
}