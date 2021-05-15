package prodotti_giac;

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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import jfx_table_row.GIAC_TableTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import prodotti_giac.beans.GIAC_DatiControllo;
import prodotti_giac.beans.GIAC_DatiProdotto;
import sing.FornitoreSing;

import javax.swing.*;
import java.net.URL;
import java.sql.SQLException;
import java.text.DateFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class GIAC_ShowDataController implements Initializable
{
	private ArrayList<Integer> al_row_compiled = new ArrayList<>();
	private String img_ok_path = "img/giac_ok.png";
	private String img_err_path = "img/giac_no.png";
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private TreeMap<String, ArrayList<GIAC_DatiControllo>> tm_dati_controllo = new TreeMap<>();
	private TreeMap<Integer, GIAC_DatiProdotto> tm_prodotti = new TreeMap<>();
	private final TreeMap<Integer, ArrayList<String>> tm_anno2mesi = new TreeMap<>();
	private ArrayList<String> al_locked_cell = new ArrayList<>();
	private String start_date = "";
	private String end_date = "";
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final Metodi metodi = new Metodi();
	
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private ComboBox<String> jcb_mese;
	@FXML
	private Button jb_inserisci;
	@FXML
	private TableView<GIAC_TableTRow> jt_view;
	@FXML
	private TableColumn<GIAC_TableTRow, String> colCodice;
	@FXML
	private TableColumn<GIAC_TableTRow, String> colNome;
	@FXML
	private TableColumn<GIAC_TableTRow, String> colFornitore;
	@FXML
	private TableColumn<GIAC_TableTRow, String> colGiacEffettiva;
	@FXML
	private TableColumn<GIAC_TableTRow, String> colGiacDB;
	@FXML
	private TableColumn<GIAC_TableTRow, Image> colCorretto;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		UserData user = UserSing.getInstance(false, "").getUtenteLoggato();
		
		if (user.getIdGruppo() != 8 && user.getIdGruppo() != 3 && user.getIdGruppo() != 4)
			jb_inserisci.setVisible(false);
		
		initTable();
		getMinPeriodo();
		getDatiGiacControllo();
	}
	
	private void initTable()
	{
		jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colGiacDB.setCellValueFactory(new PropertyValueFactory<>("giacDB"));
		
		colGiacEffettiva.setCellValueFactory(new PropertyValueFactory<>("giacEffettiva"));
		colGiacEffettiva.setCellFactory(TextFieldTableCell.forTableColumn());
		colGiacEffettiva.setOnEditCommit((TableColumn.CellEditEvent<GIAC_TableTRow, String> event) ->
				event.getTableView().getItems().get(event.getTablePosition().getRow()).setGiacEffettiva(event.getNewValue()));
		
		colCorretto.setCellFactory(param ->
		{
			ImageView img = new ImageView();
			
			TableCell<GIAC_TableTRow, Image> cell = new TableCell<GIAC_TableTRow, Image>()
			{
				@Override
				public void updateItem(Image item, boolean empty)
				{
					if (!empty && item != null)
						img.setImage(item);
					else
						img.setImage(null);
				}
			};
			
			cell.setGraphic(img);
			
			return cell;
		});
		colCorretto.setCellValueFactory(new PropertyValueFactory<>("img"));
	}
	
	private void getMinPeriodo()
	{
		jcb_anno.getItems().clear();
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT DISTINCT mese, anno "
					+ "FROM prodotti_controllo_giac "
					+ "WHERE mese IS NOT NULL "
					+ "ORDER BY anno, mese";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (!al_res.isEmpty())
			{
				for (TreeMap<String, String> tm_res : al_res)
				{
					int anno = Integer.parseInt(tm_res.get("anno"));
					int mese = Integer.parseInt(tm_res.get("mese"));
					ArrayList<String> al_mesi = tm_anno2mesi.getOrDefault(anno, new ArrayList<>());
					
					if (al_mesi.isEmpty())
						al_mesi.add("");
					
					String str = getMonthNameByNumber(mese);
					
					str = str.substring(0, 1).toUpperCase() + str.substring(1);
					
					al_mesi.add(str);
					
					tm_anno2mesi.put(anno, al_mesi);
				}
				
				Integer curr_month = getCurrentMonth();
				
				if (curr_month != null)
				{
					String str = getMonthNameByNumber(curr_month);
					
					str = str.substring(0, 1).toUpperCase() + str.substring(1);
					
					ArrayList<String> al_mesi = tm_anno2mesi.getOrDefault(getCurrentYear(), new ArrayList<>());
					
					if (!al_mesi.contains(str))
						al_mesi.add(str);
					
					tm_anno2mesi.put(getCurrentYear(), al_mesi);
				}
			}
			else
			{
				Integer curr_month = getCurrentMonth();
				
				if (curr_month != null)
				{
					String str = getMonthNameByNumber(getCurrentMonth());
					
					str = str.substring(0, 1).toUpperCase() + str.substring(1);
					
					ArrayList<String> al_mesi = new ArrayList<>();
					
					al_mesi.add("");
					al_mesi.add(str);
					
					tm_anno2mesi.put(getCurrentYear(), al_mesi);
				}
			}
			
			jcb_anno.getItems().add("");
			
			for (int i_anno : tm_anno2mesi.keySet())
				jcb_anno.getItems().add(Integer.toString(i_anno));
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getMinPeriodo in GIAC_ShowDataController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private String getMonthNameByNumber(int month)
	{
		return new DateFormatSymbols().getMonths()[month];
	}
	
	private void getDatiGiacControllo()
	{
		try
		{
			tm_dati_controllo = new TreeMap<>();
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT pcg.codice_prodotto, pcg.giac_controllo, "
					+ "pcg.giac_db, pcg.ts_controllo, pcg.mese, pcg.anno, ap.nome, "
					+ "f.nome, f.codice "
					+ "FROM prodotti_controllo_giac pcg, archivio_prodotti ap, "
					+ "archivio_prodotti2fornitore ap2f, fornitore f "
					+ "WHERE pcg.codice_prodotto = ap.codice "
					+ "AND pcg.codice_prodotto = ap2f.codice_prodotto "
					+ "AND ap.codice = ap2f.codice_prodotto "
					+ "AND pcg.codice_fornitore = ap2f.codice_fornitore "
					+ "AND ap2f.codice_fornitore = f.codice "
					+ "AND pcg.giac_controllo IS NOT NULL "
					+ "AND pcg.giac_db IS NOT NULL "
					+ "AND ap.in_produzione = true ";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm_res : al_res)
			{
				String codice_prodotto = tm_res.get("pcg.codice_prodotto");
				String codice_fornitore = tm_res.get("f.codice");
				GIAC_DatiControllo dc = new GIAC_DatiControllo();
				
				dc.setCodiceProdotto(tm_res.get("pcg.codice_prodotto"));
				dc.setGiacControllo(metodi.approssimaDouble(Double.parseDouble(tm_res.get("pcg.giac_controllo").replace(",", ".")), 2));
				dc.setGiacDB(metodi.approssimaDouble(Double.parseDouble(tm_res.get("pcg.giac_db").replace(",", ".")), 2));
				dc.setTsControllo(tm_res.get("pcg.ts_controllo"));
				dc.setMese(Integer.parseInt(tm_res.get("pcg.mese")));
				dc.setAnno(Integer.parseInt(tm_res.get("pcg.anno")));
				dc.setNomeProdotto(tm_res.get("ap.nome"));
				dc.setFornitore(tm_res.get("f.nome"));
				
				ArrayList<GIAC_DatiControllo> al = tm_dati_controllo.getOrDefault(codice_prodotto + ";" + codice_fornitore, new ArrayList<>());
				
				al.add(dc);
				
				tm_dati_controllo.put(codice_prodotto + ";" + codice_fornitore, al);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getDatiGiacControllo in GIAC_ShowDataController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private int loadPreviousData()
	{
		tm_prodotti = new TreeMap<>();
		int i_out = 0;
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sel_mese = jcb_mese.getSelectionModel().getSelectedItem();
			String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
			int month_number = getMonthNumberByName(sel_mese);
			int year_number = Integer.parseInt(sel_anno);
			String sql_select = "SELECT pcg.codice_prodotto, ap.nome, f.nome, pcg.ordine " +
					"FROM archivio_prodotti ap, prodotti_controllo_giac pcg, fornitore f " +
					"WHERE pcg.codice_prodotto = ap.codice " +
					"AND f.codice = pcg.codice_fornitore " +
					"AND pcg.mese = " + month_number + " " +
					"AND pcg.anno = " + year_number + " " +
					"AND ap.tipo = 'colorante' " +
					"AND ap.in_produzione = true " +
					"ORDER BY pcg.ordine";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			i_out = al_res.size();
			
			if (!al_res.isEmpty())
				for (int i = 0; i < al_res.size(); i++)
				{
					TreeMap<String, String> ht = al_res.get(i);
					GIAC_DatiProdotto dp = new GIAC_DatiProdotto();
					
					dp.setCodice(ht.get("pcg.codice_prodotto"));
					dp.setNome(ht.get("ap.nome"));
					dp.setFornitore(ht.get("f.nome"));
					
					tm_prodotti.put(i, dp);
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo loadPreviousData in GIAC_ShowDataController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
		
		return i_out;
	}
	
	private GIAC_DatiProdotto getGiacFromCodice(String cod, Vector<Hashtable<String, String>> v)
	{
		GIAC_DatiProdotto dp = new GIAC_DatiProdotto();
		
		for (Hashtable<String, String> ht : v)
			if ((ht.get("codice") + ";" + ht.get("nome_for")).equals(cod))
			{
				dp.setCodice(ht.get("codice"));
				dp.setFornitore(ht.get("nome_for"));
				dp.setNome(ht.get("nome_prod"));
			}
		
		return dp;
	}
	
	private void getDatiProdotti(String inizio, String fine)
	{
		int dati_load_count = loadPreviousData();
		
		if (dati_load_count == 0)
		{
			tm_prodotti = new TreeMap<>();
			
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				String sql_select_totale = "SELECT ap.codice, ap.nome AS nome_prod, f.nome " +
						"FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f, " +
						"prodotti_magazzino pm " +
						"WHERE ap.codice = ap2f.codice_prodotto " +
						"AND ap2f.codice_fornitore = f.codice " +
						"AND ap2f.codice_prodotto = pm.codice_prodotto " +
						"AND ap2f.codice_fornitore = pm.codice_fornitore " +
						"UNION " +
						"SELECT ap.codice, ap.nome AS nome_prod, f.nome " +
						"FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f, " +
						"prodotti_uso_cc pcc " +
						"WHERE ap.codice = ap2f.codice_prodotto " +
						"AND ap2f.codice_fornitore = f.codice " +
						"AND ap2f.codice_prodotto = pcc.id_prodotto " +
						"AND ap2f.codice_fornitore = pcc.codice_fornitore " +
						"AND pcc.data_inserimento >= '" + LocalDate.now().minusMonths(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 00:00:00' " +
						"AND pcc.data_inserimento <= '" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59' " +
						"ORDER BY codice, nome_prod, nome";
				
				Vector<String> v_par = new Vector<>();
				
				v_par.add("codice");
				v_par.add("nome_prod");
				v_par.add("nome_for");
				
				Vector<Hashtable<String, String>> v_prodotti_totale = con.getResult(sql_select_totale, v_par);
				ArrayList<GIAC_DatiProdotto> al_prodotti_controllo = new ArrayList<>();
				
				for (int i = 0; i < v_prodotti_totale.size(); i++)
				{
					Hashtable<String, String> ht_temp =v_prodotti_totale.get(i);
					String codice =  ht_temp.get("codice") + ";" + ht_temp.get("nome_for");
					
					al_prodotti_controllo.add(getGiacFromCodice(codice, v_prodotti_totale));
				}
				
				ArrayList<TreeMap<String, String>> al_insert = new ArrayList<>();
				String table = "prodotti_controllo_giac";
				String sel_mese = jcb_mese.getSelectionModel().getSelectedItem();
				String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
				int year_number = Integer.parseInt(sel_anno);
				int month_number = getMonthNumberByName(sel_mese);
				Integer count = 0;
				
				for (GIAC_DatiProdotto item : al_prodotti_controllo)
				{
					TreeMap<String, String> tm = new TreeMap<>();
					tm.put("codice_prodotto", item.getCodice());
					tm.put("anno", Integer.toString(year_number));
					tm.put("mese", Integer.toString(month_number));
					tm.put("ordine", count.toString());
					
					try
					{
						tm.put("codice_fornitore", FornitoreSing.getInstance(false).getFornitoreByNome(item.getFornitore()).getCodice());
					}
					catch (NullPointerException ex)
					{
						System.err.println(" ERR " + item.getFornitore() + " " + item.getCodice());
					}
					
					al_insert.add(tm);
					tm_prodotti.put(count, item);
					count++;
				}
				
				con.insertAl(al_insert, table);
				con.close();
			}
			catch (SQLException ex)
			{
				ex.printStackTrace();
				CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getDatiProdotti in GIAC_ShowDataController");
				CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			}
		}
	}
	
	private boolean isDataOk(String data_check)
	{
		String sel_mese = jcb_mese.getSelectionModel().getSelectedItem();
		String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
		int current_year = Integer.parseInt(sel_anno);
		
		if (!sel_mese.equals("") && !sel_anno.equals(""))
		{
			String s_start_date = "";
			String s_end_date = "";
			int month_number = getMonthNumberByName(sel_mese);
			String s_mese = "";
			
			if (month_number + 1 < 10)
				s_mese = "0" + (month_number + 1);
			else
				s_mese = Integer.toString(month_number + 1);
			
			s_start_date = current_year + "-" + s_mese + "-01 00:00:00";
			s_end_date = current_year + "-" + s_mese + "-" + getLastMonthDay(current_year, month_number) + " 23:59:59";
			
			try
			{
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				Date d_start = sdf.parse(s_start_date);
				Date d_end = sdf.parse(s_end_date);
				Date d_check = sdf.parse(data_check);
				
				return d_check.getTime() >= d_start.getTime() && d_check.getTime() <= d_end.getTime();
			}
			catch (ParseException ex)
			{
				return false;
			}
		}
		
		return false;
	}
	
	private int getCurrentYear()
	{
		return Calendar.getInstance().get(Calendar.YEAR);
	}
	
	private int getMonthNumberByName(String month_name)
	{
		try
		{
			Date d = new SimpleDateFormat("MMMM", Locale.ITALIAN).parse(month_name);
			Calendar c = Calendar.getInstance();
			
			c.setTime(d);
			
			return c.get(Calendar.MONTH);
		}
		catch (ParseException ignored) { }
		
		return -1;
	}
	
	private int getLastMonthDay(int year, int month)
	{
		Calendar c = Calendar.getInstance();
		
		c.set(Calendar.DAY_OF_MONTH, 1);
		c.set(Calendar.YEAR, year);
		c.set(Calendar.MONTH, month);
		c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DATE));
		
		return c.get(Calendar.DAY_OF_MONTH);
	}
	
	private Integer getCurrentMonth()
	{
		if (Calendar.getInstance().get(Calendar.DAY_OF_MONTH) > 15)
			return Calendar.getInstance().get(Calendar.MONTH);
		
		return null;
	}
	
	private double getGiacenzaAttuale(String codice_prodotto, String codice_fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT SUM(peso_lotto * numero_lotti) "
					+ "FROM prodotti_magazzino "
					+ "WHERE codice_prodotto = '" + codice_prodotto + "' "
					+ "AND codice_fornitore = '" + codice_fornitore + "' "
					+ "GROUP BY codice_prodotto";
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			if (v_res.isEmpty())
				return 0;
			
			return metodi.approssimaDouble(
					Double.parseDouble(v_res.get(0).get("SUM(peso_lotto * numero_lotti)").replace(",", ".")), 2);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getGiacenzaAttuale in GIAC_ShowDataController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			
			return 0;
		}
	}
	
	private void fillTable()
	{
		al_locked_cell = new ArrayList<>();
		al_row_compiled = new ArrayList<>();
		
		jt_view.getItems().clear();
		
		ArrayList<GIAC_TableTRow> al_row = new ArrayList<>();
		int i = 0;
		
		for (Map.Entry<Integer, GIAC_DatiProdotto> entry : tm_prodotti.entrySet())
		{
			GIAC_DatiProdotto dp = entry.getValue();
			GIAC_TableTRow row = new GIAC_TableTRow();
			
			row.setCodice(dp.getCodice());
			row.setNome(dp.getNome());
			row.setFornitore(dp.getFornitore());
			
			ArrayList<GIAC_DatiControllo> al = tm_dati_controllo.getOrDefault(dp.getCodice() + ";" +
					FornitoreSing.getInstance(false).getFornitoreByNome(dp.getFornitore()).getCodice(), new ArrayList<>());
			
			if (!al.isEmpty())
			{
				boolean trovato = false;
				boolean giac_ok = false;
				
				for (GIAC_DatiControllo dc : al)
					if (isDataOk(dc.getTsControllo()))
					{
						row.setGiacEffettiva(Double.toString(dc.getGiacControllo()));
						row.setGiacDB(Double.toString(dc.getGiacDB()));
						
						trovato = true;
						
						al_locked_cell.add(i + "");
						al_row_compiled.add(i);
						
						if (dc.getGiacControllo() == dc.getGiacDB())
							giac_ok = true;
						
						break;
					}
				
				if (trovato)
				{
					if (giac_ok)
						row.setImg(new Image(img_ok_path));
					else
						row.setImg(new Image(img_err_path));
				}
				else
					row.setImg(null);
			}
			else
				row.setImg(null);
			
			al_row.add(row);
			
			i++;
		}
		
		Integer current_month = getCurrentMonth();
		String sel_mese = jcb_mese.getSelectionModel().getSelectedItem();
		int month_number = getMonthNumberByName(sel_mese);
		int current_year = getCurrentYear();
		String sel_year = jcb_anno.getSelectionModel().getSelectedItem();
		int i_sel_anno = Integer.parseInt(sel_year);
		
		if (current_month != null && (current_month != month_number || current_year != i_sel_anno))
			for (int j = 0; j < jt_view.getItems().size(); j++)
				al_locked_cell.add(j + "");
		
		ObservableList<GIAC_TableTRow> data = FXCollections.observableArrayList(al_row);
		
		jt_view.setItems(data);
	}
	
	@FXML
	private void annoSelChange(ActionEvent event)
	{
		String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
		
		jcb_mese.getItems().clear();
		initTable();
		
		if (sel_anno != null && !sel_anno.isEmpty())
		{
			ArrayList<String> al_mesi = tm_anno2mesi.get(Integer.parseInt(sel_anno));
			
			for (String s : al_mesi)
				jcb_mese.getItems().add(s);
			
			jcb_mese.getSelectionModel().select(0);
		}
	}
	
	@FXML
	private void maseSelChange(ActionEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			initTable();
			
			String sel_mese = jcb_mese.getSelectionModel().getSelectedItem();
			String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
			
			if (sel_mese != null && !sel_mese.isEmpty() &&
					sel_anno != null && !sel_anno.isEmpty())
			{
				int month_number = getMonthNumberByName(sel_mese);
				int current_year = Integer.parseInt(sel_anno);
				
				Calendar cal_end = Calendar.getInstance();
				cal_end.set(Calendar.YEAR, current_year);
				cal_end.set(Calendar.MONTH, month_number);
				
				Calendar cal_start = (Calendar) cal_end.clone();
				cal_start.add(Calendar.MONTH, -12);
				
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				start_date = sdf.format(cal_start.getTime());
				end_date = sdf.format(cal_end.getTime());
				
				getDatiGiacControllo();
				getDatiProdotti(start_date, end_date);
				fillTable();
			}
			
			loadingWindow.dispose();
		});
	}
	
	@FXML
	private void inserisciBtnClick(MouseEvent event)
	{
		if (!areGiacOk())
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Inserire solo numeri nella colonna delle giacenze",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				String sel_mese = jcb_mese.getSelectionModel().getSelectedItem();
				int month_number = getMonthNumberByName(sel_mese);
				String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
				int year_number = Integer.parseInt(sel_anno);
				
				for (int i = 0; i < jt_view.getItems().size(); i++)
				{
					GIAC_TableTRow row = jt_view.getItems().get(i);
					
					if (row.getGiacEffettiva() != null && !row.getGiacEffettiva().isEmpty() && !al_row_compiled.contains(i))
					{
						double giac_attuale = metodi.approssimaDouble(getGiacenzaAttuale(row.getCodice(),
								FornitoreSing.getInstance(false).getFornitoreByNome(row.getFornitore()).getCodice()), 2);
						
						String sql_update = "UPDATE prodotti_controllo_giac "
								+ "SET giac_controllo = " + row.getGiacEffettiva() + ", "
								+ "giac_db = " + giac_attuale + " "
								+ "WHERE codice_prodotto = '" + row.getCodice() + "' "
								+ "AND codice_fornitore = '" + FornitoreSing.getInstance(false).getFornitoreByNome(row.getFornitore()).getCodice() + "' "
								+ "AND mese = " + month_number + " "
								+ "AND anno = " + year_number;
						
						con.update(sql_update);
					}
				}
				
				con.close();
				
				jcb_mese.getSelectionModel().select(0);
				jcb_mese.getSelectionModel().select(sel_mese);
			}
			catch (SQLException ex)
			{
				ex.printStackTrace();
				CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo inserisciBtnClick in GIAC_ShowDataController");
				CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			}
			
			loadingWindow.dispose();
		});
	}
	
	private boolean areGiacOk()
	{
		for (int i = 0; i < jt_view.getItems().size(); i++)
		{
			String val_giac = jt_view.getItems().get(i).getGiacEffettiva().trim();
			
			if (!val_giac.isEmpty() && !al_row_compiled.contains(i))
			{
				try
				{
					Double.parseDouble(val_giac.replace(",", "."));
				}
				catch (NumberFormatException ex)
				{
					return false;
				}
			}
		}
		
		return true;
	}
	
	@FXML
	private void colGiacEffEditStart(TableColumn.CellEditEvent<GIAC_TableTRow, String> event)
	{
		String key = event.getTablePosition().getRow() + "";
		
		if (al_locked_cell.contains(key))
			jt_view.edit(-1, null);
	}
}