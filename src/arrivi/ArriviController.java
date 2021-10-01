package arrivi;

import device.utils.CustomLogger;
import fornitore.beans.Fornitore;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import jfx_table_row.ArriviTRow;
import metodiFX.utils.DateFunction;
import metodiFX.utils.LoadingWindow;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import sing.FornitoreSing;

import javax.swing.*;
import java.net.URL;
import java.sql.SQLException;
import java.util.*;

public class ArriviController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final Metodi metodi = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	
	@FXML
	private Button jb_cerca;
	@FXML
	private DatePicker jdc_inizio;
	@FXML
	private DatePicker jdc_fine;
	@FXML
	private DatePicker jdc_ddt_inizio;
	@FXML
	private DatePicker jdc_ddt_fine;
	@FXML
	private ComboBox<String> jcb_fornitore;
	@FXML
	private TextField jtf_prodotto;
	@FXML
	private TextField jtf_ddt_num;
	@FXML
	private TableView<ArriviTRow> jt_view;
	@FXML
	private TableColumn<ArriviTRow, String> colCodice;
	@FXML
	private TableColumn<ArriviTRow, String> colNome;
	@FXML
	private TableColumn<ArriviTRow, String> colFornitore;
	@FXML
	private TableColumn<ArriviTRow, String> colNumBollaArrivo;
	@FXML
	private TableColumn<ArriviTRow, String> colDataBollaArrivo;
	@FXML
	private TableColumn<ArriviTRow, String> colNumLotti;
	@FXML
	private TableColumn<ArriviTRow, String> colPesoLotto;
	@FXML
	private TableColumn<ArriviTRow, String> colTotQta;
	@FXML
	private TableColumn<ArriviTRow, String> colLotto;
	@FXML
	private TableColumn<ArriviTRow, String> colDataArrivo;
	@FXML
	private TableColumn<ArriviTRow, String> colNumOrdine;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		initCBoxFornitore();
		setTableArrivi();
		getListaOrdini();
	}
	
	private void initCBoxFornitore()
	{
		jcb_fornitore.getItems().clear();
		jcb_fornitore.getItems().add("");
		
		ArrayList<String> al_fornitori = new ArrayList<>();
		
		for (Fornitore fornitore : FornitoreSing.getInstance(false).getListaFornitori())
			if (!al_fornitori.contains(fornitore.getNome()))
				al_fornitori.add(fornitore.getNome());
		
		Collections.sort(al_fornitori);
		
		for (String s : al_fornitori)
			jcb_fornitore.getItems().add(s);
	}
	
	private void setTableArrivi()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colNumBollaArrivo.setCellValueFactory(new PropertyValueFactory<>("numBollaArrivo"));
		colDataBollaArrivo.setCellValueFactory(new PropertyValueFactory<>("dataBollaArrivo"));
		colNumLotti.setCellValueFactory(new PropertyValueFactory<>("numLotti"));
		colPesoLotto.setCellValueFactory(new PropertyValueFactory<>("pesoLotto"));
		colTotQta.setCellValueFactory(new PropertyValueFactory<>("totQta"));
		colLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colDataArrivo.setCellValueFactory(new PropertyValueFactory<>("dataArrivo"));
		colNumOrdine.setCellValueFactory(new PropertyValueFactory<>("numOrdine"));
	}
	
	private void getListaOrdini()
	{
		String s_nome = "";
		String s_temp_nome = jtf_prodotto.getText().toUpperCase();
		
		for (int i = 0; i < s_temp_nome.split(" ").length; i++)
			s_nome += s_temp_nome.split(" ")[i] + "%";
		
		Vector<String> v_par = new Vector<>();
		v_par.add("id");
		v_par.add("nome");
		v_par.add("fornitore");
		v_par.add("lotto");
		v_par.add("num lotti");
		v_par.add("peso lotto");
		v_par.add("peso tot");
		v_par.add("data arrivo");
		v_par.add("id ordine");
		v_par.add("ddt arrivo");
		v_par.add("ddt data arrivo");
		
		String s_sql = "SELECT ap.codice, ap.nome, f.nome,  pi.lotto, pi.numero_lotti, pi.peso_lotto, " +
				"pi.numero_lotti * pi.peso_lotto as peso_tot, pi.data_arrivo, pi.id_ordine, " +
				"pa.ddt_numero, pa.ddt_data " +
				"FROM archivio_prodotti ap " +
				"INNER JOIN archivio_prodotti2fornitore ap2f ON ap.codice = ap2f.codice_prodotto " +
				"INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice " +
				"INNER JOIN prodotti_ordine po ON ap2f.codice_prodotto = po.id_prodotto " +
				"AND ap2f.codice_fornitore = po.codice_fornitore " +
				"INNER JOIN prodotti_in pi ON pi.codice_prodotto = po.id_prodotto " +
				"AND pi.codice_fornitore = po.codice_fornitore AND po.id = pi.id_ordine " +
				"LEFT JOIN prodotti_arrivo pa ON pa.id = pi.id_arrivo " +
				"WHERE ap.codice IS NOT NULL ";
		
		if (!jtf_prodotto.getText().isEmpty())
			s_sql += "AND (ap.nome LIKE '%" + s_nome + "%' OR "
					+ "ap.codice LIKE '%" + s_nome + "%') ";
		
		if (jcb_fornitore.getSelectionModel().getSelectedItem() != null &&
				!jcb_fornitore.getSelectionModel().getSelectedItem().isEmpty())
			s_sql += "AND f.nome = '" +
					jcb_fornitore.getSelectionModel().getSelectedItem() + "' ";
		
		if (jdc_inizio.getValue() != null)
			s_sql += "AND pi.data_arrivo >= '" +
					dateFunction.localDate2String(jdc_inizio.getValue(), "yyyy-MM-dd") + " 00:00:00' ";
		
		if (jdc_fine.getValue() != null)
			s_sql += "AND pi.data_arrivo <= '" +
					dateFunction.localDate2String(jdc_fine.getValue(), "yyyy-MM-dd") + " 23:59:59' ";
		
		if (!jtf_ddt_num.getText().isEmpty())
			s_sql += "AND pa.ddt_numero = '" + jtf_ddt_num.getText().trim() + "' ";
		
		if (jdc_ddt_inizio.getValue() != null)
			s_sql += "AND pa.ddt_data >= '" +
					dateFunction.localDate2String(jdc_ddt_inizio.getValue(), "yyyy-MM-dd") + " 23:59:59' ";
		
		if (jdc_ddt_fine.getValue() != null)
			s_sql += "AND pa.ddt_data <= '" +
					dateFunction.localDate2String(jdc_ddt_fine.getValue(), "yyyy-MM-dd") + " 23:59:59' ";
		
		s_sql += "ORDER BY pi.data_arrivo DESC, po.data_ordine DESC, f.nome";
		
		try
		{
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = conPG.getResult(s_sql, v_par);
			
			conPG.close();
			
			ArrayList<ArriviTRow> al_data = new ArrayList<>();
			
			if (v_res != null && !v_res.isEmpty())
				for (Hashtable<String, String> ht_temp : v_res)
				{
					ArriviTRow row = new ArriviTRow();
					
					row.setCodice(ht_temp.get("id"));
					row.setNome(ht_temp.get("nome"));
					row.setFornitore(ht_temp.get("fornitore"));
					row.setNumLotti(ht_temp.get("num lotti"));
					
					if (ht_temp.get("peso lotto") != null)
						row.setPesoLotto(Double.toString(
								metodi.approssimaDouble(Double.parseDouble(ht_temp.get("peso lotto")), 2)));
					
					if (ht_temp.get("peso tot") != null)
						row.setTotQta(Double.toString(
								metodi.approssimaDouble(Double.parseDouble(ht_temp.get("peso tot")), 2)));
					
					row.setLotto(ht_temp.get("lotto"));
					row.setDataArrivo(ht_temp.get("data arrivo"));
					row.setNumOrdine(ht_temp.get("id ordine"));
					
					if (ht_temp.get("ddt arrivo") != null)
					{
						row.setNumBollaArrivo(ht_temp.get("ddt arrivo"));
						row.setDataBollaArrivo(ht_temp.get("ddt data arrivo"));
					}
					
					al_data.add(row);
				}
			
			ObservableList<ArriviTRow> data = FXCollections.observableArrayList(al_data);
			
			jt_view.setItems(data);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getListaOrdini in ArriviController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, s_sql);
		}
	}
	
	@FXML
	private void cercaBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			getListaOrdini();
			loadingWindow.dispose();
		});
	}
}