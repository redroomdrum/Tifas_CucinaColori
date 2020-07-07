package prodotti_giac_premio;

import device.utils.CustomLogger;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.MouseEvent;
import jfx_table_row.PPG_TableTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import prodotti_giac_premio.beans.PPG_GiacData;
import prodotti_giac_premio.beans.PPG_ProdottoApertura;
import prodotti_giac_premio.beans.PPG_ProdottoDati;
import sing.FornitoreSing;
import sing.ProdottiUsoCCSing;

import javax.swing.*;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class PPG_ShowDataTableController implements Initializable
{
	private TreeMap<String, ArrayList<PPG_ProdottoDati>> tm_dati_prod = new TreeMap<>();
	private ArrayList<Integer> al_locked_col = new ArrayList<>();
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	private FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private DateFunction dateFunction = DateFunction.getInstance();
	private Metodi met = new Metodi();
	private ArrayList<PPG_ProdottoApertura> al_qta_aperta = new ArrayList<>();
	private ProdottiUsoCCSing pccSing = ProdottiUsoCCSing.getInstance(false);
	private boolean performChange = false;
	
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private ComboBox<String> jcb_tipo;
	@FXML
	private TableView<PPG_TableTRow> jt_view_data;
	@FXML
	private TableColumn<PPG_TableTRow, String> colCodice;
	@FXML
	private TableColumn<PPG_TableTRow, String> colNome;
	@FXML
	private TableColumn<PPG_TableTRow, String> colFornitore;
	@FXML
	private TableColumn<PPG_TableTRow, String> colGennaio;
	@FXML
	private TableColumn<PPG_TableTRow, String> colFebbraio;
	@FXML
	private TableColumn<PPG_TableTRow, String> colMarzo;
	@FXML
	private TableColumn<PPG_TableTRow, String> colAprile;
	@FXML
	private TableColumn<PPG_TableTRow, String> colMaggio;
	@FXML
	private TableColumn<PPG_TableTRow, String> colGiugno;
	@FXML
	private TableColumn<PPG_TableTRow, String> colLuglio;
	@FXML
	private TableColumn<PPG_TableTRow, String> colAgosto;
	@FXML
	private TableColumn<PPG_TableTRow, String> colSettembre;
	@FXML
	private TableColumn<PPG_TableTRow, String> colOttobre;
	@FXML
	private TableColumn<PPG_TableTRow, String> colNovembre;
	@FXML
	private TableColumn<PPG_TableTRow, String> colDicembre;
	@FXML
	private Button jb_inserisci;
	@FXML
	private Button jb_update_cc;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		jb_inserisci.setVisible(false);
		UserData user = UserSing.getInstance(false, "").getUtenteLoggato();
		
		if (user.getIdGruppo() == 8 || user.getIdGruppo() == 4)
			jb_inserisci.setVisible(true);
		
		Boolean b_res = dialogCreator.showConfirmDialogV2("",
				"I dati delle giacenze sono aggiornati alla data " +
						dateFunction.localDateTime2String(pccSing.getLastUpdate(), "yyyy-MM-dd HH:mm:ss") +
				"\nVuoi aggiornarli ora?",
				"", "Si", "No");
		
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			if (b_res != null && b_res)
				pccSing = ProdottiUsoCCSing.getInstance(true);
			
			setJCBAnno();
			setJCBTipo();
			setLockedCol();
			initTableView();
			getDatiProdotti();
			getGiacenzeProdotto();
			getScatoleAperteProdotti();
			
			if (tm_dati_prod != null)
				insertDatiTable();
			
			loadingWindow.dispose();
			
			performChange = true;
		});
	}
	
	private void initTableView()
	{
		jt_view_data.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view_data.getSelectionModel().setCellSelectionEnabled(true);
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("totale"));
		
		colGennaio.setCellFactory(TextFieldTableCell.forTableColumn());
		colGennaio.setCellValueFactory(new PropertyValueFactory<>("gennaio"));
		colGennaio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setGennaio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colFebbraio.setCellFactory(TextFieldTableCell.forTableColumn());
		colFebbraio.setCellValueFactory(new PropertyValueFactory<>("febbraio"));
		colFebbraio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setFebbraio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colMarzo.setCellFactory(TextFieldTableCell.forTableColumn());
		colMarzo.setCellValueFactory(new PropertyValueFactory<>("marzo"));
		colMarzo.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setMarzo(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colAprile.setCellFactory(TextFieldTableCell.forTableColumn());
		colAprile.setCellValueFactory(new PropertyValueFactory<>("aprile"));
		colAprile.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setAprile(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colMaggio.setCellFactory(TextFieldTableCell.forTableColumn());
		colMaggio.setCellValueFactory(new PropertyValueFactory<>("maggio"));
		colMaggio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setMaggio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colGiugno.setCellFactory(TextFieldTableCell.forTableColumn());
		colGiugno.setCellValueFactory(new PropertyValueFactory<>("giugno"));
		colGiugno.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setGiugno(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colLuglio.setCellFactory(TextFieldTableCell.forTableColumn());
		colLuglio.setCellValueFactory(new PropertyValueFactory<>("luglio"));
		colLuglio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setLuglio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colAgosto.setCellFactory(TextFieldTableCell.forTableColumn());
		colAgosto.setCellValueFactory(new PropertyValueFactory<>("agosto"));
		colAgosto.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setAgosto(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colSettembre.setCellFactory(TextFieldTableCell.forTableColumn());
		colSettembre.setCellValueFactory(new PropertyValueFactory<>("settembre"));
		colSettembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setSettembre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colOttobre.setCellFactory(TextFieldTableCell.forTableColumn());
		colOttobre.setCellValueFactory(new PropertyValueFactory<>("ottobre"));
		colOttobre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setOttobre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colNovembre.setCellFactory(TextFieldTableCell.forTableColumn());
		colNovembre.setCellValueFactory(new PropertyValueFactory<>("novembre"));
		colNovembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setNovembre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colDicembre.setCellFactory(TextFieldTableCell.forTableColumn());
		colDicembre.setCellValueFactory(new PropertyValueFactory<>("dicembre"));
		colDicembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setDicembre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
	}
	
	private String getValoreGiacChecked(TableColumn.CellEditEvent<PPG_TableTRow, String> event)
	{
		String codice_prodotto = jt_view_data.getItems().get(event.getTablePosition().getRow()).getCodice();
		String codice_fornitore = fornitoreSing.getFornitoreByNome(jt_view_data.getItems().get(event.getTablePosition().getRow()).getTotale()).getCodice();
		double max_giac = getQtaAperta(codice_prodotto, codice_fornitore) + getGiacPrecedente(codice_prodotto, codice_fornitore);
		
		if (!isValoreOk(event.getNewValue()))
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Valore inserito non valido.\nSono accettati solo numeri", "", Alert.AlertType.WARNING);
			
			return "";
		}
		
		double giac_inserita = Double.parseDouble(event.getNewValue().replace(",", "."));
		
		if (giac_inserita > max_giac)
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Valore inserito non valido.\n" +
							"La giacenza inserita supera la giacenza massima di " + max_giac, "", Alert.AlertType.WARNING);
			
			return "";
		}
		
		return event.getNewValue();
	}
	
	private void setJCBAnno()
	{
		try
		{
			int min_anno = getCurrentYear();
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT MIN(data_giacenza) "
					+ "FROM prodotti_giacenza";
			System.out.println(sql_select);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			if (!v_res.isEmpty())
			{
				Hashtable<String, String > ht = v_res.get(0);
				
				if (ht.get("MIN(data_giacenza)") != null)
					min_anno = getAnnoByData(ht.get("MIN(data_giacenza)"));
			}
			
			if (min_anno == getCurrentYear())
				jcb_anno.getItems().add(Integer.toString(min_anno));
			else
				for (int i = min_anno; i <= getCurrentYear(); i++)
					jcb_anno.getItems().add(Integer.toString(i));
			
			jcb_anno.getSelectionModel().select(Integer.toString(getCurrentYear()));
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private void setJCBTipo()
	{
		jcb_tipo.getItems().clear();
		jcb_tipo.getItems().add("Prodotti liquidi");
		jcb_tipo.getItems().add("Prodotti silos");
		jcb_tipo.getItems().add("Prodotti manuali");
		jcb_tipo.getSelectionModel().select("Prodotti liquidi");
	}
	
	private void setLockedCol()
	{
		al_locked_col.add(0);
		al_locked_col.add(1);
		al_locked_col.add(2);
		
		int current_month = getCurrentMonth() + 3;
		int max_edit_month = current_month - 1;
		
		for (int i = 3; i < max_edit_month; i++)
			al_locked_col.add(i);
		
		for (int i = current_month + 1; i < 15; i++)
			al_locked_col.add(i);
		
		UserData user = UserSing.getInstance(false, "").getUtenteLoggato();
		
		if (user.getIdGruppo() != 8 && user.getIdGruppo() != 3 && user.getIdGruppo() != 4)
			for (int i = 3; i <= 15; i++)
				al_locked_col.add(i);
	}
	
	private int getMeseByData(String data)
	{
		return Integer.parseInt(data.split("-")[1]);
	}
	
	private int getAnnoByData(String data)
	{
		return Integer.parseInt(data.split("-")[0]);
	}
	
	private int getCurrentYear()
	{
		return Calendar.getInstance().get(Calendar.YEAR);
	}
	
	private int getCurrentMonth()
	{
		return Calendar.getInstance().get(Calendar.MONTH);
	}
	
	private LocalDateTime getCurrentTS()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql = "SELECT now()";
			Vector<Hashtable<String, String>> v_res = con.getResult(sql);
			
			con.close();
			
			return dateFunction.string2LocalDateTime(v_res.get(0).get("now()").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
		}
		catch (SQLException e)
		{
			return null;
		}
	}
	
	private void getDatiProdotti()
	{
		tm_dati_prod = new TreeMap<>();
		
		ArrayList<PPG_ProdottoDati> al_liquidi = getDatiProdottiLiquidi();
		ArrayList<PPG_ProdottoDati> al_silos = getDatiProdottiSilos();
		ArrayList<PPG_ProdottoDati> al_manuali = getDatiProdottiManuale();
		
		al_liquidi.sort(Comparator.comparing(PPG_ProdottoDati::getNome));
		al_silos.sort(Comparator.comparing(PPG_ProdottoDati::getNome));
		al_manuali.sort(Comparator.comparing(PPG_ProdottoDati::getNome));
		
		tm_dati_prod.put("Prodotti liquidi", al_liquidi);
		tm_dati_prod.put("Prodotti silos", al_silos);
		tm_dati_prod.put("Prodotti manuali", al_manuali);
	}
	
	private ArrayList<PPG_ProdottoDati> getDatiProdottiLiquidi()
	{
		ArrayList<PPG_ProdottoDati> al_dati_prod = new ArrayList<>();
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT ap.codice, ap.nome, f.nome "
					+ "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
					+ "WHERE ap.codice = ap2f.codice_prodotto "
					+ "AND ap2f.codice_fornitore = f.codice "
					+ "AND ap.uso = 't' "
					+ "AND ap.stato_fisico = 'liquido' "
					+ "AND ap.tipo = 'prodotto' "
					+ "AND ap.in_produzione = true "
					+ "AND ap.codice NOT LIKE 'TEMP%' "
					+ "ORDER BY ap.nome, f.nome";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				PPG_ProdottoDati ppg_pd = new PPG_ProdottoDati();
				
				ppg_pd.setCodice(tm.get("ap.codice"));
				ppg_pd.setNome(tm.get("ap.nome"));
				ppg_pd.setFornitore(tm.get("f.nome"));
				
				al_dati_prod.add(ppg_pd);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
		
		return al_dati_prod;
	}
	
	private ArrayList<PPG_ProdottoDati> getDatiProdottiSilos()
	{
		ArrayList<PPG_ProdottoDati> al_dati_prod = new ArrayList<>();
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT DISTINCT ap.nome, ap.codice, f.nome " +
					"FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f, prodotti_giacenza pg " +
					"WHERE ap.codice = ap2f.codice_prodotto " +
					"AND ap2f.codice_fornitore = f.codice " +
					"AND ap2f.codice_prodotto = pg.codice_prodotto " +
					"AND ap2f.codice_fornitore = pg.codice_fornitore " +
					"AND ap.uso = 't' " +
					"AND ap.codice NOT LIKE 'TEMP%' " +
					"AND ap.id_progr_cc IS NOT NULL";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				PPG_ProdottoDati ppg_pd = new PPG_ProdottoDati();
				
				ppg_pd.setCodice(tm.get("ap.codice"));
				ppg_pd.setNome(tm.get("ap.nome"));
				ppg_pd.setFornitore(tm.get("f.nome"));
				
				al_dati_prod.add(ppg_pd);
			}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
		
		return al_dati_prod;
	}
	
	private ArrayList<PPG_ProdottoDati> getDatiProdottiManuale()
	{
		ArrayList<PPG_ProdottoDati> al_dati_prod = new ArrayList<>();
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT ap.nome, ap.codice, f.nome, f.codice " +
					"FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f " +
					"WHERE ap.codice = ap2f.codice_prodotto " +
					"AND ap2f.codice_fornitore = f.codice " +
					"AND ap.uso = 't' " +
					"AND ap.tipo = 'colorante' " +
					"AND ap.codice NOT LIKE 'TEMP%' " +
					"AND ap.id_progr_cc IS NULL";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
				if (pccSing.isLottoProdottoAperto(tm.get("ap.codice"),
						tm.get("f.codice"), "Manuale"))
				{
					PPG_ProdottoDati ppg_pd = new PPG_ProdottoDati();
					
					ppg_pd.setCodice(tm.get("ap.codice"));
					ppg_pd.setNome(tm.get("ap.nome"));
					ppg_pd.setFornitore(tm.get("f.nome"));
					
					al_dati_prod.add(ppg_pd);
				}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
		
		return al_dati_prod;
	}
	
	private String getInClauseProdotti()
	{
		String out = "";
		ArrayList<String> al_codici_prod = new ArrayList<>();
		
		for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry : tm_dati_prod.entrySet())
			for (PPG_ProdottoDati ppgProdottoDati : entry.getValue())
				al_codici_prod.add(ppgProdottoDati.getCodice());
		
		for (int i = 0; i < al_codici_prod.size(); i++)
		{
			if (i == 0)
				out = "'" + al_codici_prod.get(i) + "'";
			else
				out += ", '" + al_codici_prod.get(i) + "'";
		}
		
		return out;
	}
	
	private void getGiacenzeProdotto()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT pg.codice_prodotto, pg.data_giacenza, pg.qta, f.nome, pg.ts_inserimento "
					+ "FROM prodotti_giacenza pg, fornitore f "
					+ "WHERE pg.codice_fornitore = f.codice "
					+ "AND pg.codice_prodotto IN (" + getInClauseProdotti() + ") "
					+ "ORDER BY pg.data_giacenza";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (!al_res.isEmpty())
				for (TreeMap<String, String> tm : al_res)
				{
					String codice = tm.get("pg.codice_prodotto");
					String fornitore = tm.get("f.nome");
					
					for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry : tm_dati_prod.entrySet())
						for (PPG_ProdottoDati dato : entry.getValue())
							if (dato.getCodice().equals(codice) && dato.getFornitore().equals(fornitore))
							{
								LocalDate data_giac = dateFunction.string2LocalDate(tm.get("pg.data_giacenza"));
								LocalDateTime ts_inserimento = dateFunction.string2LocalDateTime(
										tm.get("pg.ts_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
								Double giac = Double.parseDouble(tm.get("pg.qta").replace(",", "."));
								
								dato.addGiacenza(data_giac, ts_inserimento, met.approssimaDouble(giac, 2));
							}
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private LocalDateTime getMaxTSGiac(String codice_prodotto, String codice_fornitore)
	{
		for (PPG_ProdottoDati dato : tm_dati_prod.get(jcb_tipo.getSelectionModel().getSelectedItem()))
			if (dato.getCodice().equals(codice_prodotto) &&
					fornitoreSing.getFornitoreByNome(dato.getFornitore()).getCodice().equals(codice_fornitore))
			{
				TreeMap<LocalDate, PPG_GiacData> tm_giac = dato.getTmGiacenzaMese();
				
				if (tm_giac.isEmpty())
					return dateFunction.string2LocalDateTime(jcb_anno.getSelectionModel().getSelectedItem() +
							"-01-01 00:00:00", "yyyy-MM-dd HH:mm:ss");
				
				LocalDateTime max_ts = tm_giac.firstEntry().getValue().getTsInserimento();
				
				for (Map.Entry<LocalDate, PPG_GiacData> entry : tm_giac.entrySet())
					if (entry.getValue().getTsInserimento().isAfter(max_ts))
						max_ts = entry.getValue().getTsInserimento();
				
				return max_ts;
			}
		
		return dateFunction.string2LocalDateTime(jcb_anno.getSelectionModel().getSelectedItem() +
				"-01-01 00:00:00", "yyyy-MM-dd HH:mm:ss");
	}
	
	private void getScatoleAperteProdotti()
	{
		try
		{
			al_qta_aperta = new ArrayList<>();
			
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry : tm_dati_prod.entrySet())
				for (PPG_ProdottoDati dato : entry.getValue())
				{
					String codice_prod = dato.getCodice();
					String codice_fornitore = fornitoreSing.getFornitoreByNome(dato.getFornitore()).getCodice();
					LocalDateTime max_ts = getMaxTSGiac(codice_prod, codice_fornitore);
					
					al_qta_aperta.add(pccSing.getScatoleAperteProd(codice_prod, codice_fornitore,
							(max_ts != null ? dateFunction.localDateTime2String(max_ts, "yyyy-MM-dd HH:mm:ss") : "2000-01-01 00:00:00"),
							getCurrentTS()));
				}
			
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private void insertDatiTable()
	{
		jt_view_data.getItems().clear();
		
		ArrayList<PPG_TableTRow> al_data = new ArrayList<>();
		int current_year = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
		
		for (PPG_ProdottoDati dato : tm_dati_prod.get(jcb_tipo.getSelectionModel().getSelectedItem()))
		{
			PPG_TableTRow row = new PPG_TableTRow();
			
			row.setCodice(dato.getCodice());
			row.setNome(dato.getNome());
			row.setTotale(dato.getFornitore());
			
			TreeMap<LocalDate, PPG_GiacData> tm_giac = dato.getTmGiacenzaMese();
			
			if (!tm_giac.isEmpty())
				for (Map.Entry<LocalDate, PPG_GiacData> entry : tm_giac.entrySet())
				{
					int mese = getMeseByData(dateFunction.localDate2String(entry.getKey(), "yyyy-MM-dd"));
					int anno = getAnnoByData(dateFunction.localDate2String(entry.getKey(), "yyyy-MM-dd"));
					String valore = Double.toString(met.approssimaDouble(entry.getValue().getGiacenza(), 2))
							.replace(".0", "")
							.replace(".00", "");
					
					if (anno != current_year)
						continue;
					
					switch (mese)
					{
						case 1:
							row.setGennaio(valore);
							break;
						case 2:
							row.setFebbraio(valore);
							break;
						case 3:
							row.setMarzo(valore);
							break;
						case 4:
							row.setAprile(valore);
							break;
						case 5:
							row.setMaggio(valore);
							break;
						case 6:
							row.setGiugno(valore);
							break;
						case 7:
							row.setLuglio(valore);
							break;
						case 8:
							row.setAgosto(valore);
							break;
						case 9:
							row.setSettembre(valore);
							break;
						case 10:
							row.setOttobre(valore);
							break;
						case 11:
							row.setNovembre(valore);
							break;
						case 12:
							row.setDicembre(valore);
							break;
						default:
							break;
					}
				}
			
			al_data.add(row);
		}
		
		ObservableList<PPG_TableTRow> data = FXCollections.observableArrayList(al_data);
		
		jt_view_data.setItems(data);
		jt_view_data.refresh();
	}
	
	@FXML
	private void inserisciBtnClick(MouseEvent event)
	{
		if (!checkValoriQta())
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Inserire solo numeri interi come giacenza",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				int selected_year = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
				
				for (PPG_TableTRow row : jt_view_data.getItems())
				{
					String codice = row.getCodice();
					String codice_fornitore = fornitoreSing.getFornitoreByNome(row.getTotale()).getCodice();
					ArrayList<String> al_valori_mesi = row.getListaValoriMesi();
					
					for (int i = 0; i < al_valori_mesi.size(); i++)
						if (!al_valori_mesi.get(i).isEmpty())
						{
							String sql_iu = "INSERT INTO prodotti_giacenza (codice_prodotto, data_giacenza, qta, codice_fornitore) "
									+ "VALUES('" + codice + "', "
									+ "'" + selected_year + "-" + (i + 1) + "-1', "
									+ met.approssimaDouble(Double.parseDouble(al_valori_mesi.get(i)), 2) + ", "
									+ "'" + codice_fornitore + "') "
									+ "ON CONFLICT (codice_prodotto, data_giacenza, codice_fornitore) "
									+ "DO UPDATE SET qta = " + al_valori_mesi.get(i);
							
							con.update(sql_iu);
						}
				}
				
				con.close();
				
				initTableView();
				getDatiProdotti();
				getGiacenzeProdotto();
				getScatoleAperteProdotti();
				insertDatiTable();
				pccSing = ProdottiUsoCCSing.getInstance(true);
				
				loadingWindow.dispose();
				
				dialogCreator.showAlertDialog("",
						"Inserimento effettuato correttamente",
						"", Alert.AlertType.INFORMATION);
			}
			catch (SQLException ex)
			{
				ex.printStackTrace();
				CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
				loadingWindow.dispose();
			}
		});
	}
	
	private boolean checkValoriQta()
	{
		for (PPG_TableTRow row : jt_view_data.getItems())
			for (String s : row.getListaValoriMesi())
				if (s != null && !s.isEmpty())
				{
					try
					{
						Double.parseDouble(s.replace(",", "."));
					}
					catch (NumberFormatException ex)
					{
						return false;
					}
				}
		
		return true;
	}
	
	@FXML
	private void colMeseEditStart(TableColumn.CellEditEvent<PPG_TableTRow, String> event)
	{
		if (al_locked_col.contains(event.getTablePosition().getColumn()) ||
				Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem()) != getCurrentYear() ||
				jcb_tipo.getSelectionModel().getSelectedItem().equals("Prodotti silos"))
			jt_view_data.edit(-1, null);
	}
	
	private double getGiacPrecedente(String codice_prodotto, String codice_fornitore)
	{
		ArrayList<PPG_GiacData> al_giac_prod = new ArrayList<>();
		
		for (PPG_ProdottoDati dato : tm_dati_prod.get(jcb_tipo.getSelectionModel().getSelectedItem()))
			if (dato.getCodice().equals(codice_prodotto) &&
					fornitoreSing.getFornitoreByNome(dato.getFornitore()).getCodice().equals(codice_fornitore))
			{
				al_giac_prod.addAll(dato.getTmGiacenzaMese().values());
				
				break;
			}
		
		al_giac_prod.sort(Comparator.comparing(PPG_GiacData::getTsInserimento));
		
		if (al_giac_prod.isEmpty())
			return 0;
			
		return met.approssimaDouble(al_giac_prod.get(al_giac_prod.size() - 1).getGiacenza(), 2);
	}
	
	private double getQtaAperta(String codice_prodotto, String codice_fornitore)
	{
		for (PPG_ProdottoApertura ppgProdottoApertura : al_qta_aperta)
			if (ppgProdottoApertura.getCodiceProdotto().equals(codice_prodotto) &&
					ppgProdottoApertura.getCodiceFornitore().equals(codice_fornitore))
				return met.approssimaDouble(ppgProdottoApertura.getQta(), 2);
		
		return 0;
	}
	
	private boolean isValoreOk(String valore)
	{
		try
		{
			Double.parseDouble(valore.replace(",", "."));
			
			return true;
		}
		catch (NumberFormatException ex)
		{
			return false;
		}
	}
	
	@FXML
	private void jcbTipoItemStateChange(ActionEvent event)
	{
		if (performChange)
		{
			initTableView();
			insertDatiTable();
		}
	}
	
	@FXML
	private void annoSelectionChange(ActionEvent event)
	{
		if (performChange)
		{
			initTableView();
			insertDatiTable();
		}
	}
	
	@FXML
	private void updateCCBtnClick(MouseEvent mouseEvent)
	{
		inserisciBtnClick(null);
	}
}