package reso_prodotti;

import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import device.utils.ScreenUtils;
import fornitore.beans.Fornitore;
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
import jfx_table_row.StoricoResiTRow;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.AutoCompleteCBoxListener;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sing.FornitoreSing;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class ResoProdottoController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final Metodi met = new Metodi();
	private ArrayList<StoricoResiTRow> al_data = new ArrayList<>();
	
	@FXML
	private TextField jtf_prodotto;
	@FXML
	private ComboBox<String> jcb_fornitore;
	@FXML
	private DatePicker jdc_data_start;
	@FXML
	private DatePicker jdc_data_end;
	@FXML
	private Button jb_cerca;
	@FXML
	private TableView<StoricoResiTRow> jt_view;
	@FXML
	private TableColumn<StoricoResiTRow, String> colCodice;
	@FXML
	private TableColumn<StoricoResiTRow, String> colNome;
	@FXML
	private TableColumn<StoricoResiTRow, String> colFornitore;
	@FXML
	private TableColumn<StoricoResiTRow, String> colLotto;
	@FXML
	private TableColumn<StoricoResiTRow, String> colQta;
	@FXML
	private TableColumn<StoricoResiTRow, String> colDataReso;
	@FXML
	private TableColumn<StoricoResiTRow, String> colNumBolla;
	@FXML
	private TableColumn<StoricoResiTRow, String> colDataBolla;
	@FXML
	private TableColumn<StoricoResiTRow, String> colMotivazione;
	@FXML
	private Button jb_new_reso;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		resetView();
	}
	
	private void setPermessi()
	{
		UserSing userSing = UserSing.getInstance(false, "");
		
		if (userSing.getUtenteLoggato().getIdGruppo() == 1 ||
				userSing.getUtenteLoggato().getIdGruppo() == 3 ||
				userSing.getUtenteLoggato().getIdGruppo() == 5 ||
				userSing.getUtenteLoggato().getIdGruppo() == 6 ||
				userSing.getUtenteLoggato().getIdGruppo() == 9)
			jb_new_reso.setVisible(false);
	}
	
	private void resetView()
	{
		initCBox();
		initTable();
		loadData();
		fillTable(al_data);
		
		new AutoCompleteCBoxListener(jcb_fornitore);
		
		setPermessi();
	}
	
	private void initCBox()
	{
		jcb_fornitore.getItems().clear();
		jcb_fornitore.getItems().add("");
		
		ArrayList<String> al_fornitori = new ArrayList<>();
		
		for (Fornitore f : fornitoreSing.getListaFornitori())
			al_fornitori.add(f.getNome());
		
		Collections.sort(al_fornitori);
		
		for (String s : al_fornitori)
			jcb_fornitore.getItems().add(s);
	}
	
	private void initTable()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colQta.setCellValueFactory(new PropertyValueFactory<>("qta"));
		colDataReso.setCellValueFactory(new PropertyValueFactory<>("dataReso"));
		colNumBolla.setCellValueFactory(new PropertyValueFactory<>("numBolla"));
		colDataBolla.setCellValueFactory(new PropertyValueFactory<>("dataBolla"));
		colMotivazione.setCellValueFactory(new PropertyValueFactory<>("motivazione"));
	}
	
	private void loadData()
	{
		al_data = new ArrayList<>();
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT po.id, po.codice_prodotto, po.peso, po.data_uscita, "
					+ "po.data_bolla, po.motivazione, po.lotto, po.codice_fornitore, po.bolla_numero, "
					+ "ap.nome "
					+ "FROM prodotti_out po, archivio_prodotti ap, archivio_prodotti2fornitore ap2f "
					+ "WHERE po.codice_prodotto = ap.codice "
					+ "AND po.codice_fornitore = ap2f.codice_fornitore "
					+ "AND po.codice_prodotto = ap2f.codice_prodotto "
					+ "AND ap.codice = ap2f.codice_prodotto "
					+ "ORDER BY po.data_uscita DESC";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
				{
					StoricoResiTRow row = new StoricoResiTRow();
					
					row.setId(Integer.parseInt(tm_res.get("po.id")));
					row.setCodice(tm_res.get("po.codice_prodotto"));
					row.setNome(tm_res.get("ap.nome"));
					
					if (tm_res.getOrDefault("po.peso", "").isEmpty())
						row.setQta(tm_res.getOrDefault("po.peso", ""));
					else
						row.setQta(Double.toString(met.approssimaDouble(Double.parseDouble(tm_res.get("po.peso")), 2)));
					
					row.setDataReso(tm_res.getOrDefault("po.data_uscita", "").split("\\.")[0]);
					row.setDataBolla(tm_res.getOrDefault("po.data_bolla", ""));
					
					String motivazione = tm_res.getOrDefault("po.motivazione", "");
					
					if (motivazione != null && !motivazione.isEmpty())
						row.setMotivazione(String.join("\n", met.splitLineText(motivazione, 50)));
					
					row.setLotto(tm_res.getOrDefault("po.lotto", ""));
					row.setFornitore(fornitoreSing.getFornitoreByCodice(tm_res.get("po.codice_fornitore")).getNome());
					row.setNumBolla(tm_res.getOrDefault("po.bolla_numero", ""));
					
					al_data.add(row);
				}
			
			al_data.sort((o1, o2) ->
			{
				LocalDateTime ld_o1 = dateFunction.string2LocalDateTime(o1.getDataReso(), "yyyy-MM-dd HH:mm:ss");
				LocalDateTime ld_o2 = dateFunction.string2LocalDateTime(o2.getDataReso(), "yyyy-MM-dd HH:mm:ss");
				
				return ld_o2.compareTo(ld_o1);
			});
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private void fillTable(ArrayList<StoricoResiTRow> al)
	{
		ObservableList<StoricoResiTRow> data = FXCollections.observableArrayList(al);
		
		jt_view.getItems().clear();
		jt_view.setItems(data);
	}
	
	private ArrayList<StoricoResiTRow> filtraDati(String prodotto, String fornitore, LocalDate data_start, LocalDate data_end)
	{
		ArrayList<StoricoResiTRow> al_out = new ArrayList<>();
		
		for (StoricoResiTRow row : al_data)
		{
			if (prodotto != null && !prodotto.isEmpty())
			{
				prodotto = prodotto.toUpperCase();
				
				String[] s_split = prodotto.split(" ");
				boolean to_insert = false;
				boolean[] inserire = new boolean[prodotto.split(" ").length];
				
				for (int i = 0; i < inserire.length; i++)
					inserire[i] = row.getNome().contains(s_split[i]) || row.getCodice().contains(s_split[i]);
				
				to_insert = inserire[0];
				
				for (int i = 1; i < inserire.length; i++)
					to_insert = to_insert && inserire[i];
				
				if (!to_insert)
					continue;
			}
			
			if (fornitore != null && !fornitore.isEmpty())
				if (!row.getFornitore().equals(fornitore))
					continue;
			
			LocalDate ld_uscita = dateFunction.string2LocalDate(row.getDataReso().split(" ")[0]);
			
			if (data_start != null)
				if (ld_uscita.isBefore(data_start))
					continue;
			
			if (data_end != null)
				if (ld_uscita.isAfter(data_end))
					continue;
			
			al_out.add(row);
		}
		
		return al_out;
	}
	
	@FXML
	private void cercaBtnClick(MouseEvent event)
	{
		fillTable(filtraDati(jtf_prodotto.getText().trim(),
				jcb_fornitore.getSelectionModel().getSelectedItem(),
				jdc_data_start.getValue(), jdc_data_end.getValue()));
	}
	
	@FXML
	private void newResoBtnClick(MouseEvent event)
	{
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ResoProdottoInserisci.fxml"));
			Parent root = loader.load();
			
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
			
			resetView();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
}