package prodotti_giac_premio;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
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
import network.NetLogger;
import network.beans.LogType;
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
	private final ArrayList<Integer> al_locked_col = new ArrayList<>();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final ProdottiUsoCCSing pccSing = ProdottiUsoCCSing.getInstance(false);
	private final Metodi met = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	private ArrayList<PPG_ProdottoApertura> al_qta_aperta = new ArrayList<>();
	private TreeMap<String, ArrayList<PPG_ProdottoDati>> tm_dati_prod = new TreeMap<>();
	private boolean performChange = false;
	private LocalDateTime currentTs = null;
	
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private TableView<PPG_TableTRow> jt_view_data;
	@FXML
	private TableColumn<PPG_TableTRow, String> colCodice;
	@FXML
	private TableColumn<PPG_TableTRow, String> colNome;
	@FXML
	private TableColumn<PPG_TableTRow, String> colFornitore;
	@FXML
	private TableColumn<PPG_TableTRow, String> colLotto;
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
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		jb_inserisci.setVisible(false);
		UserData user = UserSing.getInstance(false, "").getUtenteLoggato();
		
		if (user.getIdGruppo() == 8 || user.getIdGruppo() == 4)
			jb_inserisci.setVisible(true);
		
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			currentTs = getCurrentTS();
			setJCBAnno();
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
		
		colCodice.setCellValueFactory(item -> item.getValue().codiceProperty());
		colNome.setCellValueFactory(item -> item.getValue().nomeProperty());
		colFornitore.setCellValueFactory(item -> item.getValue().totaleProperty());
		colLotto.setCellValueFactory(item -> item.getValue().lottoProperty());
		
		colGennaio.setCellFactory(TextFieldTableCell.forTableColumn());
		colGennaio.setCellValueFactory(item -> item.getValue().gennaioProperty());
		colGennaio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setGennaio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colFebbraio.setCellFactory(TextFieldTableCell.forTableColumn());
		colFebbraio.setCellValueFactory(item -> item.getValue().febbraioProperty());
		colFebbraio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setFebbraio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colMarzo.setCellFactory(TextFieldTableCell.forTableColumn());
		colMarzo.setCellValueFactory(item -> item.getValue().marzoProperty());
		colMarzo.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setMarzo(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colAprile.setCellFactory(TextFieldTableCell.forTableColumn());
		colAprile.setCellValueFactory(item -> item.getValue().aprileProperty());
		colAprile.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setAprile(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colMaggio.setCellFactory(TextFieldTableCell.forTableColumn());
		colMaggio.setCellValueFactory(item -> item.getValue().maggioProperty());
		colMaggio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setMaggio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colGiugno.setCellFactory(TextFieldTableCell.forTableColumn());
		colGiugno.setCellValueFactory(item -> item.getValue().giugnoProperty());
		colGiugno.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setGiugno(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colLuglio.setCellFactory(TextFieldTableCell.forTableColumn());
		colLuglio.setCellValueFactory(item -> item.getValue().luglioProperty());
		colLuglio.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setLuglio(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colAgosto.setCellFactory(TextFieldTableCell.forTableColumn());
		colAgosto.setCellValueFactory(item -> item.getValue().agostoProperty());
		colAgosto.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setAgosto(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colSettembre.setCellFactory(TextFieldTableCell.forTableColumn());
		colSettembre.setCellValueFactory(item -> item.getValue().settembreProperty());
		colSettembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setSettembre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colOttobre.setCellFactory(TextFieldTableCell.forTableColumn());
		colOttobre.setCellValueFactory(item -> item.getValue().ottobreProperty());
		colOttobre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setOttobre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colNovembre.setCellFactory(TextFieldTableCell.forTableColumn());
		colNovembre.setCellValueFactory(item -> item.getValue().novembreProperty());
		colNovembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setNovembre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
		
		colDicembre.setCellFactory(TextFieldTableCell.forTableColumn());
		colDicembre.setCellValueFactory(item -> item.getValue().dicembreProperty());
		colDicembre.setOnEditCommit((TableColumn.CellEditEvent<PPG_TableTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setDicembre(getValoreGiacChecked(event));
			jt_view_data.refresh();
		});
	}
	
	private void getScatoleAperteProdotti()
	{
		al_qta_aperta = new ArrayList<>();
		
		for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry : tm_dati_prod.entrySet())
			for (PPG_ProdottoDati dato : entry.getValue())
			{
				String codice_prod = dato.getCodice();
				String codice_fornitore = fornitoreSing.getFornitoreByNome(dato.getFornitore()).getCodice();
				LocalDateTime max_ts = getMaxTSGiac(codice_prod, codice_fornitore, dato.getLotto());
				
				al_qta_aperta.add(pccSing.getScatoleAperteProd(codice_prod, codice_fornitore, dato.getLotto(),
						(max_ts != null ? dateFunction.localDateTime2String(max_ts, "yyyy-MM-dd HH:mm:ss") : "2000-01-01 00:00:00"),
						currentTs));
			}
	}
	
	private LocalDateTime getCurrentTS()
	{
		String sql = "SELECT now()";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql);
			
			con.close();
			
			return dateFunction.string2LocalDateTime(v_res.get(0).get("now()").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getCurrentTS in PPG_ShowDataTableController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql);
			
			return null;
		}
	}
	
	private LocalDateTime getMaxTSGiac(String codice_prodotto, String codice_fornitore, String lotto)
	{
		for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry_main : tm_dati_prod.entrySet())
			for (PPG_ProdottoDati dato : entry_main.getValue())
				if (dato.getCodice().equals(codice_prodotto) &&
						fornitoreSing.getFornitoreByNome(dato.getFornitore()).getCodice().equals(codice_fornitore) &&
						dato.getLotto().equals(lotto))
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
	
	private double getGiacPrecedente(String codice_prodotto, String codice_fornitore, String lotto)
	{
		ArrayList<PPG_GiacData> al_giac_prod = new ArrayList<>();
		
		for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry_main : tm_dati_prod.entrySet())
			for (PPG_ProdottoDati dato : entry_main.getValue())
				if (dato.getCodice().equals(codice_prodotto) &&
						fornitoreSing.getFornitoreByNome(dato.getFornitore()).getCodice().equals(codice_fornitore) &&
						dato.getLotto().equals(lotto))
				{
					al_giac_prod.addAll(dato.getTmGiacenzaMese().values());
					
					break;
				}
		
		al_giac_prod.sort(Comparator.comparing(PPG_GiacData::getTsInserimento));
		
		if (al_giac_prod.isEmpty())
			return 0;
		
		return met.approssimaDouble(al_giac_prod.get(al_giac_prod.size() - 1).getGiacenza(), 2);
	}
	
	private String getValoreGiacChecked(TableColumn.CellEditEvent<PPG_TableTRow, String> event)
	{
		String codice_prodotto = jt_view_data.getItems().get(event.getTablePosition().getRow()).getCodice();
		String codice_fornitore = fornitoreSing.getFornitoreByNome(jt_view_data.getItems().get(event.getTablePosition().getRow()).getTotale()).getCodice();
		String lotto = jt_view_data.getItems().get(event.getTablePosition().getRow()).getLotto();
		double max_giac = getQtaAperta(codice_prodotto, codice_fornitore, lotto) + getGiacPrecedente(codice_prodotto, codice_fornitore, lotto);

		
		if (!isValoreOk(event.getNewValue()))
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Valore inserito non valido.\n" +
							"Sono accettati solo numeri", "", Alert.AlertType.WARNING);
			
			return "";
		}
		
		double giac_inserita = Double.parseDouble(event.getNewValue().replace(",", "."));
		
		if (giac_inserita > max_giac)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Valore inserito non valido.\n" +
							"La giacenza inserita supera la giacenza massima di " + max_giac, "", Alert.AlertType.WARNING);
			
			return "";
		}
		
		return event.getNewValue();
	}
	
	private double getQtaAperta(String codice_prodotto, String codice_fornitore, String lotto)
	{
		for (PPG_ProdottoApertura ppgProdottoApertura : al_qta_aperta)
			if (ppgProdottoApertura.getCodiceProdotto().equals(codice_prodotto) && ppgProdottoApertura.getCodiceFornitore().equals(codice_fornitore) &&
					ppgProdottoApertura.getLotto().equals(lotto))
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
	
	private void setJCBAnno()
	{
		String sql_select = "SELECT MIN(data_giacenza) "
				+ "FROM prodotti_giacenza_new";
		
		try
		{
			int min_anno = getCurrentYear();
			ConnessionePG con = new ConnessionePG(dbTifas);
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
			{
				if (min_anno < 2020)
					min_anno = 2020;
				
				for (int i = min_anno; i <= getCurrentYear(); i++)
					jcb_anno.getItems().add(Integer.toString(i));
			}
			
			jcb_anno.getSelectionModel().select(Integer.toString(getCurrentYear()));
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo setJCBAnno in PPG_ShowDataTableController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void setLockedCol()
	{
		al_locked_col.add(0);
		al_locked_col.add(1);
		al_locked_col.add(2);
		
		int current_month = getCurrentMonth() + 4;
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
	
	private void getDatiProdotti()
	{
		tm_dati_prod = new TreeMap<>();
		
		ArrayList<PPG_ProdottoDati> al_dati = getDati();
		
		al_dati.sort(Comparator.comparing(PPG_ProdottoDati::getCodice).thenComparing(PPG_ProdottoDati::getNome));
		
		tm_dati_prod.put("dati", al_dati);
	}
	
	private String getDataGiacStart()
	{
		LocalDate ld_now = LocalDate.now();
		
		if (ld_now.getMonthValue() > 2)
			return jcb_anno.getSelectionModel().getSelectedItem() + "-01-01";
		
		return (Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem()) - 1) + "-12-01";
	}
	
	private ArrayList<PPG_ProdottoDati> getDati()
	{
		ArrayList<PPG_ProdottoDati> al_dati_prod = new ArrayList<>();
		String sql_select = "SELECT ap.codice, ap.nome AS pnome, f.nome AS fnome, pcc.lotto " +
				"FROM archivio_prodotti ap " +
				"INNER JOIN archivio_prodotti2fornitore ap2f ON ap.codice = ap2f.codice_prodotto " +
				"INNER JOIN fornitore f ON f.codice = ap2f.codice_fornitore " +
				"INNER JOIN prodotti_uso_cc pcc ON ap.codice = pcc.id_prodotto AND ap2f.codice_prodotto = pcc.id_prodotto " +
				"AND ap2f.codice_fornitore = pcc.codice_fornitore " +
				// MG  archivio_prodotti2fornitore   
				"WHERE ap.uso = 't' AND ap2f.attivo = 't' " +
				"AND ap.id_progr_cc IS NULL " +
				"AND ap.in_produzione = 't' " +
				"AND ap.codice NOT LIKE 'TEMP%' " +
				"AND pcc.data_fine IS NULL " +
				"UNION " +
				"SELECT ap.codice, ap.nome AS pnome, f.nome AS fnome, pg.lotto " +
				"FROM archivio_prodotti ap " +
				"INNER JOIN archivio_prodotti2fornitore ap2f ON ap.codice = ap2f.codice_prodotto " +
				"INNER JOIN fornitore f ON f.codice = ap2f.codice_fornitore " +
				"INNER JOIN prodotti_giacenza_new pg ON ap.codice = pg.codice_prodotto AND f.codice = pg.codice_fornitore " +
				// MG  archivio_prodotti2fornitore   
				"WHERE ap.uso = 't' AND ap2f.attivo = 't' " +
				"AND ap.id_progr_cc IS NULL " +
				"AND ap.in_produzione = 't' " +
				"AND ap.codice NOT LIKE 'TEMP%' " +
				"AND pg.data_giacenza >= '" + getDataGiacStart() + "' " +
				"AND pg.data_giacenza <= '" + jcb_anno.getSelectionModel().getSelectedItem() + "-12-31' " +
				"ORDER BY codice, pnome, fnome";
		Vector<String> v_par = new Vector<>();
		
		v_par.add("ap.codice");
		v_par.add("ap.nome");
		v_par.add("f.nome");
		v_par.add("pcc.lotto");
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> al_res = con.getResult(sql_select, v_par);
			
			con.close();
			
			for (Hashtable<String, String> tm : al_res)
			{
				PPG_ProdottoDati ppg_pd = new PPG_ProdottoDati();
				
				ppg_pd.setCodice(tm.get("ap.codice"));
				ppg_pd.setNome(tm.get("ap.nome"));
				ppg_pd.setFornitore(tm.get("f.nome"));
				ppg_pd.setLotto(tm.get("pcc.lotto"));
				
				al_dati_prod.add(ppg_pd);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDati in PPG_ShowDataTableController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
		
		return al_dati_prod;
	}
	
	private String getInClauseProdotti()
	{
		StringBuilder out = new StringBuilder();
		ArrayList<String> al_codici_prod = new ArrayList<>();
		
		for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry : tm_dati_prod.entrySet())
			for (PPG_ProdottoDati ppgProdottoDati : entry.getValue())
				al_codici_prod.add(ppgProdottoDati.getCodice());
		
		for (int i = 0; i < al_codici_prod.size(); i++)
		{
			if (i == 0)
				out = new StringBuilder("'" + al_codici_prod.get(i) + "'");
			else
				out.append(", '").append(al_codici_prod.get(i)).append("'");
		}
		
		return out.toString();
	}
	
	private void getGiacenzeProdotto()
	{
		String sql_select = "SELECT pg.codice_prodotto, pg.data_giacenza, pg.qta, f.nome, pg.ts_inserimento, pg.lotto "
				+ "FROM prodotti_giacenza_new pg, fornitore f "
				+ "WHERE pg.codice_fornitore = f.codice "
				+ "AND f.attivo = 't' "
				+ "AND pg.codice_prodotto IN (" + getInClauseProdotti() + ") "
				+ "ORDER BY pg.data_giacenza";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (!al_res.isEmpty())
				for (TreeMap<String, String> tm : al_res)
				{
					String codice = tm.get("pg.codice_prodotto");
					String fornitore = tm.get("f.nome");
					String lotto = tm.get("pg.lotto");
					
					for (Map.Entry<String, ArrayList<PPG_ProdottoDati>> entry : tm_dati_prod.entrySet())
						for (PPG_ProdottoDati dato : entry.getValue())
							if (dato.getCodice().equals(codice) && dato.getFornitore().equals(fornitore) && dato.getLotto().equals(lotto))
							{
								LocalDate data_giac = dateFunction.string2LocalDate(tm.get("pg.data_giacenza"));
								LocalDateTime ts_inserimento = dateFunction.string2LocalDateTime(
										tm.get("pg.ts_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
								double giac = Double.parseDouble(tm.get("pg.qta").replace(",", "."));
								
								dato.addGiacenza(data_giac, ts_inserimento, met.approssimaDouble(giac, 2), lotto);
							}
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getGiacenzeProdotto in PPG_ShowDataTableController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void insertDatiTable()
	{
		jt_view_data.getItems().clear();
		
		ArrayList<PPG_TableTRow> al_data = new ArrayList<>();
		int current_year = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
		
		for (PPG_ProdottoDati dato : tm_dati_prod.get("dati"))
		{
			TreeMap<LocalDate, PPG_GiacData> tm_giac = dato.getTmGiacenzaMese();
			PPG_TableTRow row_main = new PPG_TableTRow();
			
			row_main.setCodice(dato.getCodice());
			row_main.setNome(dato.getNome());
			row_main.setTotale(dato.getFornitore());
			row_main.setLotto(dato.getLotto());
			
			al_data.add(row_main);
			
			if (!tm_giac.isEmpty())
				for (Map.Entry<LocalDate, PPG_GiacData> entry : tm_giac.entrySet())
				{
					PPG_GiacData ppgGiacData = entry.getValue();
					PPG_TableTRow row = new PPG_TableTRow();
					
					row.setCodice(dato.getCodice());
					row.setNome(dato.getNome());
					row.setTotale(dato.getFornitore());
					
					int mese = getMeseByData(dateFunction.localDate2String(entry.getKey(), "yyyy-MM-dd"));
					int anno = getAnnoByData(dateFunction.localDate2String(entry.getKey(), "yyyy-MM-dd"));
					String valore = Double.toString(met.approssimaDouble(entry.getValue().getGiacenza(), 2));
					
					if (anno != current_year)
						continue;
					
					switch (mese)
					{
						case 1:row.setGennaio(valore);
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
					
					row.setLotto(ppgGiacData.getLotto());
					
					al_data.add(row);
				}
		}
		
		al_data = refactorData(al_data);
		
		ObservableList<PPG_TableTRow> data = FXCollections.observableArrayList(al_data);
		
		jt_view_data.setItems(data);
		jt_view_data.refresh();
	}
	
	private ArrayList<PPG_TableTRow> refactorData(ArrayList<PPG_TableTRow> al_data)
	{
		ArrayList<PPG_TableTRow> al_out = new ArrayList<>();
		
		for (PPG_TableTRow data : al_data)
			addOrReplace(al_out, data);
		
		return al_out;
	}
	
	private void addOrReplace(ArrayList<PPG_TableTRow> al_out, PPG_TableTRow data)
	{
		PPG_TableTRow item2edit = null;
		int index_item = -1;
		
		for (int i = 0; i < al_out.size(); i++)
		{
			PPG_TableTRow row = al_out.get(i);
			
			if (row.getCodice().equals(data.getCodice()) && row.getTotale().equals(data.getTotale()) && row.getLotto().equals(data.getLotto()))
			{
				index_item = i;
				item2edit = row;
				
				break;
			}
		}
		
		if (item2edit != null)
		{
			if (item2edit.getGennaio().isEmpty() && !data.getGennaio().isEmpty())
				item2edit.setGennaio(data.getGennaio());
			
			if (item2edit.getFebbraio().isEmpty() && !data.getFebbraio().isEmpty())
				item2edit.setFebbraio(data.getFebbraio());
			
			if (item2edit.getMarzo().isEmpty() && !data.getMarzo().isEmpty())
				item2edit.setMarzo(data.getMarzo());
			
			if (item2edit.getAprile().isEmpty() && !data.getAprile().isEmpty())
				item2edit.setAprile(data.getAprile());
			
			if (item2edit.getMaggio().isEmpty() && !data.getMaggio().isEmpty())
				item2edit.setMaggio(data.getMaggio());
			
			if (item2edit.getGiugno().isEmpty() && !data.getGiugno().isEmpty())
				item2edit.setGiugno(data.getGiugno());
			
			if (item2edit.getLuglio().isEmpty() && !data.getLuglio().isEmpty())
				item2edit.setLuglio(data.getLuglio());
			
			if (item2edit.getAgosto().isEmpty() && !data.getAgosto().isEmpty())
				item2edit.setAgosto(data.getAgosto());
			
			if (item2edit.getSettembre().isEmpty() && !data.getSettembre().isEmpty())
				item2edit.setSettembre(data.getSettembre());
			
			if (item2edit.getOttobre().isEmpty() && !data.getOttobre().isEmpty())
				item2edit.setOttobre(data.getOttobre());
			
			if (item2edit.getNovembre().isEmpty() && !data.getNovembre().isEmpty())
				item2edit.setNovembre(data.getNovembre());
			
			if (item2edit.getDicembre().isEmpty() && !data.getDicembre().isEmpty())
				item2edit.setDicembre(data.getDicembre());
			
			al_out.remove(index_item);
			al_out.add(index_item, item2edit);
		}
		else
			al_out.add(data);
	}
	
	@FXML
	private void inserisciBtnClick(MouseEvent event)
	{
		if (!checkValoriQta())
		{
			DialogCreator.showAlertDialog("Attenzione",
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
					String lotto = row.getLotto();
					ArrayList<String> al_valori_mesi = row.getListaValoriMesi();
					
					for (int i = 0; i < al_valori_mesi.size(); i++)
						if (!al_valori_mesi.get(i).isEmpty())
						{
							String sql_iu = "INSERT INTO prodotti_giacenza_new (codice_prodotto, data_giacenza, qta, codice_fornitore, lotto) " +
									"VALUES('" + codice + "', " +
									"'" + selected_year + "-" + (i + 1) + "-1', " +
									met.approssimaDouble(Double.parseDouble(al_valori_mesi.get(i)), 2) + ", " +
									"'" + codice_fornitore + "'," +
									"'" + lotto + "') " +
									"ON CONFLICT (codice_prodotto, data_giacenza, codice_fornitore, lotto) " +
									"DO UPDATE SET qta = " + al_valori_mesi.get(i);
							
							con.update(sql_iu);
						}
				}
				
				con.close();
				
				currentTs = getCurrentTS();
				initTableView();
				getDatiProdotti();
				getGiacenzeProdotto();
				getScatoleAperteProdotti();
				
				if (tm_dati_prod != null)
					insertDatiTable();
				
				performChange = true;
				
				loadingWindow.dispose();
				
				DialogCreator.showAlertDialog("",
						"Inserimento effettuato correttamente",
						"", Alert.AlertType.INFORMATION);
			}
			catch (SQLException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo inserisciBtnClick in PPG_ShowDataTableController");
				netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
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
				Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem()) != getCurrentYear() &&
				!(Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem()) == (getCurrentYear() -1)  && getCurrentMonth() == 0 ))
			jt_view_data.edit(-1, null);
	}
	
	@FXML
	private void annoSelectionChange(ActionEvent event)
	{
		if (performChange)
		{
			initTableView();
			
			getDatiProdotti();
			getGiacenzeProdotto();
			
			insertDatiTable();
		}
	}
}