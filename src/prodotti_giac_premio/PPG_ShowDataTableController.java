package prodotti_giac_premio;

import device.utils.CustomLogger;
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
import prodotti_giac_premio.beans.PPG_GiacData;
import prodotti_giac_premio.beans.PPG_ProdottoDati;
import sing.FornitoreSing;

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
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final Metodi met = new Metodi();
	private TreeMap<String, ArrayList<PPG_ProdottoDati>> tm_dati_prod = new TreeMap<>();
	private boolean performChange = false;
	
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
			setJCBAnno();
			setLockedCol();
			initTableView();
			getDatiProdotti();
			getGiacenzeProdotto();
			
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
	
	private String getValoreGiacChecked(TableColumn.CellEditEvent<PPG_TableTRow, String> event)
	{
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
	
	private void getDatiProdotti()
	{
		tm_dati_prod = new TreeMap<>();
		
		ArrayList<PPG_ProdottoDati> al_dati = getDati();
		
		al_dati.sort(Comparator.comparing(PPG_ProdottoDati::getCodice).thenComparing(PPG_ProdottoDati::getNome));
		
		tm_dati_prod.put("dati", al_dati);
	}
	
	private ArrayList<PPG_ProdottoDati> getDati()
	{
		ArrayList<PPG_ProdottoDati> al_dati_prod = new ArrayList<>();
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT ap.codice, ap.nome, f.nome, pcc.lotto " +
					"FROM archivio_prodotti ap " +
					"INNER JOIN archivio_prodotti2fornitore ap2f ON ap.codice = ap2f.codice_prodotto " +
					"INNER JOIN fornitore f ON f.codice = ap2f.codice_fornitore " +
					"INNER JOIN prodotti_uso_cc pcc ON ap.codice = pcc.id_prodotto AND ap2f.codice_prodotto = pcc.id_prodotto " +
					"AND ap2f.codice_fornitore = pcc.codice_fornitore " +
					"WHERE ap.uso = 't' " +
					"AND ap.id_progr_cc IS NULL " +
					"AND ap.in_produzione = true " +
					"AND ap.codice NOT LIKE 'TEMP%' " +
					"AND pcc.data_fine IS NULL " +
					"ORDER BY ap.codice, ap.nome, f.nome";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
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
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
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
							if (dato.getCodice().equals(codice) && dato.getFornitore().equals(fornitore))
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
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex, sql_select);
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
									"ON CONFLICT (codice_prodotto, data_giacenza, codice_fornitore) " +
									"DO UPDATE SET qta = " + al_valori_mesi.get(i);
							
							con.update(sql_iu);
						}
				}
				
				con.close();
				
				initTableView();
				getDatiProdotti();
				getGiacenzeProdotto();
				
				if (tm_dati_prod != null)
					insertDatiTable();
				
				performChange = true;
				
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
				Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem()) != getCurrentYear())
			jt_view_data.edit(-1, null);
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
}