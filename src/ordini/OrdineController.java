package ordini;

import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import device.utils.ScreenUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.StoricoOrdiniTRow;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;

public class OrdineController implements Initializable
{
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private Metodi metodi = new Metodi();
	
	@FXML
	private Button jb_aggiorna;
	@FXML
	private Button jb_gestisci;
	@FXML
	private Button jb_nuovo;
	@FXML
	private TableView<StoricoOrdiniTRow> jt_view;
	@FXML
	private TableColumn<StoricoOrdiniTRow, String> colNumOrdine;
	@FXML
	private TableColumn<StoricoOrdiniTRow, String> colCodice;
	@FXML
	private TableColumn<StoricoOrdiniTRow, String> colNome;
	@FXML
	private TableColumn<StoricoOrdiniTRow, String> colFornitore;
	@FXML
	private TableColumn<StoricoOrdiniTRow, String> colQtaOrdine;
	@FXML
	private TableColumn<StoricoOrdiniTRow, String> colQtaArrivata;
	@FXML
	private TableColumn<StoricoOrdiniTRow, String> colDataOrdine;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		initTableStoricoOrdini();
		getListaOrdini();
		setPermessi();
	}
	
	private void setPermessi()
	{
		UserSing userSing = UserSing.getInstance(false, "");
		
		if (userSing.getUtenteLoggato().getIdGruppo() == 1 ||
				userSing.getUtenteLoggato().getIdGruppo() == 3 ||
				userSing.getUtenteLoggato().getIdGruppo() == 5 ||
				userSing.getUtenteLoggato().getIdGruppo() == 6 ||
				userSing.getUtenteLoggato().getIdGruppo() == 9)
		{
			jb_gestisci.setDisable(true);
			jb_nuovo.setDisable(true);
		}
	}
	
	private void initTableStoricoOrdini()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colNumOrdine.setCellValueFactory(new PropertyValueFactory<>("numOrdine"));
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colQtaOrdine.setCellValueFactory(new PropertyValueFactory<>("qtaOrdine"));
		colQtaArrivata.setCellValueFactory(new PropertyValueFactory<>("qtaArrivata"));
		colDataOrdine.setCellValueFactory(new PropertyValueFactory<>("dataOrdine"));
	}
	
	private void getListaOrdini()
	{
		try
		{
			Vector<String> v_par = new Vector<>();
			v_par.add("id");
			v_par.add("codice");
			v_par.add("nome");
			v_par.add("fornitore");
			v_par.add("data");
			v_par.add("qta ordine");
			v_par.add("qta arrivo");
			
			String s_sql = " SELECT  po.id, po.id_prodotto, ap.nome, f.nome, "
					+ " po.data_ordine, po.qta_ordine, "
					+ " SUM(pi.numero_lotti * pi.peso_lotto) "
					+ " FROM prodotti_ordine po "
					+ " LEFT JOIN prodotti_in pi "
					+ " ON pi.codice_prodotto = po.id_prodotto "
					+ " AND po.id = pi.id_ordine "
					+ " AND pi.codice_fornitore = po.codice_fornitore "
					+ " INNER JOIN archivio_prodotti ap ON ap.codice = po.id_prodotto "
					+ " INNER JOIN archivio_prodotti2fornitore ap2f ON ap2f.codice_prodotto = ap.codice "
					+ " AND ap2f.codice_fornitore = po.codice_fornitore "
					+ " INNER JOIN fornitore f  ON ap2f.codice_fornitore = f.codice "
					+ " WHERE po.stato = 't' "
					+ " AND po.attivo = 't' "
					+ " GROUP BY po.id, po.id_prodotto,po.qta_ordine,po.qta_arrivo,  "
					+ "ap.nome,po.data_ordine,f.nome"
					+ " HAVING SUM(pi.numero_lotti * pi.peso_lotto) IS NULL OR "
					+ " SUM(pi.numero_lotti * pi.peso_lotto) <> po.qta_ordine "
					+ " ORDER BY po.id DESC";
			
			System.out.println(s_sql);
			
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = conPG.getResult(s_sql, v_par);
			
			conPG.close();
			
			ArrayList<StoricoOrdiniTRow> al_data = new ArrayList<>();
			
			if (!v_res.isEmpty())
				for (Hashtable<String, String> ht_temp : v_res)
				{
					String s_qta_a = ht_temp.get("qta arrivo");
					
					if (s_qta_a == null || s_qta_a.isEmpty())
						s_qta_a = "0";
					
					StoricoOrdiniTRow row = new StoricoOrdiniTRow();
					
					row.setNumOrdine(ht_temp.get("id"));
					row.setCodice(ht_temp.get("codice"));
					row.setNome(ht_temp.get("nome"));
					row.setFornitore(ht_temp.get("fornitore"));
					row.setQtaOrdine(Double.toString(metodi.approssimaDouble(Double.parseDouble(ht_temp.get("qta ordine")), 2)));
					row.setQtaArrivata(Double.toString(metodi.approssimaDouble(Double.parseDouble(s_qta_a), 2)));
					row.setDataOrdine(ht_temp.get("data"));
					
					al_data.add(row);
				}
			
			ObservableList<StoricoOrdiniTRow> data = FXCollections.observableArrayList(al_data);
			
			jt_view.setItems(data);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
		
		setPermessi();
	}
	
	@FXML
	private void aggiornaBtnClick(MouseEvent event)
	{
		getListaOrdini();
	}
	
	@FXML
	private void gestisciBtnClick(MouseEvent event)
	{
		StoricoOrdiniTRow sel_row = jt_view.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Non è stato selezionato un ordine da gestire",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("OrdineCrea.fxml"));
			Parent root = loader.load();
			OrdineCreaController controller = loader.getController();
			
			controller.initView(sel_row.getNumOrdine());
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			
			if (!ScreenUtils.getInstance().isFXMLWindowSizeOk(stage_new))
			{
				boolean b_res = dialogCreator.showConfirmDialog("Attenzione",
						"La finestra che si sta per aprire risulta\n" +
								"essere di dimensioni maggiori a quelle del proprio schermo.\n" +
								"Vuoi procedere lo stesso?",
						"", "Si", "No");
				
				if (!b_res)
					return;
			}
			
			stage_new.showAndWait();
			
			getListaOrdini();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
		
		getListaOrdini();
	}
	
	@FXML
	private void nuovoBtnClick(MouseEvent event)
	{
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("OrdineCrea.fxml"));
			Parent root = loader.load();
			OrdineCreaController controller = loader.getController();
			
			controller.initView(null);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			
			if (!ScreenUtils.getInstance().isFXMLWindowSizeOk(stage_new))
			{
				boolean b_res = dialogCreator.showConfirmDialog("Attenzione",
						"La finestra che si sta per aprire risulta\n" +
								"essere di dimensioni maggiori a quelle del proprio schermo.\n" +
								"Vuoi procedere lo stesso?",
						"", "Si", "No");
				
				if (!b_res)
					return;
			}
			
			stage_new.showAndWait();
			
			getListaOrdini();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
}