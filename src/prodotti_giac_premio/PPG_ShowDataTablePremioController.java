package prodotti_giac_premio;

import device.utils.CustomLogger;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import jfx_table_row.PPG_TableTRow;
import metodiFX.utils.LoadingWindow;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import prodotti_giac_premio.beans.PPG_ProdottoDatiPremio;

import javax.swing.*;
import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class PPG_ShowDataTablePremioController implements Initializable
{
	private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final Metodi metodi = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	private ArrayList<PPG_ProdottoDatiPremio> al_dati_prod = new ArrayList<>();
	
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private TableView<PPG_TableTRow> jt_view_data;
	@FXML
	private TableColumn<PPG_TableTRow, String> colCodice;
	@FXML
	private TableColumn<PPG_TableTRow, String> colNome;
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
	private TableColumn<PPG_TableTRow, String> colTotale;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		initTableView();
		getDatiProdotti();
		getGiacenzeProdottoLiquidi(getCurrentYear());
		getGiacenzeProdottoPolveri(getCurrentYear());
		insertDatiTable();
		setJCBAnno();
	}
	
	private void initTableView()
	{
		jt_view_data.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view_data.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colGennaio.setCellValueFactory(new PropertyValueFactory<>("gennaio"));
		colFebbraio.setCellValueFactory(new PropertyValueFactory<>("febbraio"));
		colMarzo.setCellValueFactory(new PropertyValueFactory<>("marzo"));
		colAprile.setCellValueFactory(new PropertyValueFactory<>("aprile"));
		colMaggio.setCellValueFactory(new PropertyValueFactory<>("maggio"));
		colGiugno.setCellValueFactory(new PropertyValueFactory<>("giugno"));
		colLuglio.setCellValueFactory(new PropertyValueFactory<>("luglio"));
		colAgosto.setCellValueFactory(new PropertyValueFactory<>("agosto"));
		colSettembre.setCellValueFactory(new PropertyValueFactory<>("settembre"));
		colOttobre.setCellValueFactory(new PropertyValueFactory<>("ottobre"));
		colNovembre.setCellValueFactory(new PropertyValueFactory<>("novembre"));
		colDicembre.setCellValueFactory(new PropertyValueFactory<>("dicembre"));
		colTotale.setCellValueFactory(new PropertyValueFactory<>("totale"));
	}
	
	private void setJCBAnno()
	{
		int min_year = 2018;
		int current_year = getCurrentYear();
		
		jcb_anno.getItems().clear();
		
		for (int i = min_year; i <= current_year; i++)
			jcb_anno.getItems().add(Integer.toString(i));
		
		jcb_anno.getSelectionModel().select(Integer.toString(current_year));
	}
	
	private int getCurrentYear()
	{
		return Calendar.getInstance().get(Calendar.YEAR);
	}
	
	private int getCurrentMonth()
	{
		return Calendar.getInstance().get(Calendar.MONTH);
	}
	
	private int getMeseByData(String data)
	{
		return Integer.parseInt(data.split("-")[1]);
	}
	
	private void getDatiProdotti()
	{
		String sql_select = "SELECT codice, nome, stato_fisico, premio "
				+ "FROM archivio_prodotti "
				+ "WHERE uso = 't' "
				+ "AND tipo = 'prodotto' "
				+ "AND premio IS NOT NULL "
				+ "ORDER BY nome";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm_res : al_res)
			{
				PPG_ProdottoDatiPremio ppg_pd = new PPG_ProdottoDatiPremio();
				
				ppg_pd.setCodice(tm_res.get("codice"));
				ppg_pd.setNome(tm_res.get("nome"));
				ppg_pd.setStatoFisico(tm_res.get("stato_fisico"));
				ppg_pd.setPremio(Integer.parseInt(tm_res.get("premio")));
				
				al_dati_prod.add(ppg_pd);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDatiProdotti in PPG_ShowDataTablePremioController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void getGiacenzeProdottoPolveri(int anno)
	{
		String s_in_prod = "";
		
		for (PPG_ProdottoDatiPremio prodotto : al_dati_prod)
			if (prodotto.getStatoFisico().equals("polvere"))
			{
				if (s_in_prod.isEmpty())
					s_in_prod = "'" + prodotto.getCodice() + "'";
				else
					s_in_prod += ",'" + prodotto.getCodice() + "'";
			}
		
		String sql_select = "SELECT id_prodotto, SUM(peso_lotto), "
				+ "CONCAT('" + anno + "-', EXTRACT(MONTH FROM data_inserimento), '-1') AS data_giac "
				+ "FROM prodotti_uso_cc "
				+ "WHERE id_prodotto IN (" + s_in_prod + ") "
				+ "AND data_inserimento >= '" + anno + "-01-01 00:00:00' "
				+ "AND data_inserimento <= '" + anno + "-12-31 23:59:59' "
				+ "GROUP BY id_prodotto, data_giac "
				+ "ORDER BY data_giac";
		Vector<String> v_par = new Vector<>();
		
		v_par.add("codice_prodotto");
		v_par.add("qta");
		v_par.add("data_giac");
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String >> v_res = con.getResult(sql_select, v_par);
			
			con.close();
			
			if (!v_res.isEmpty())
				for (Hashtable<String, String> ht : v_res)
				{
					String codice = ht.get("codice_prodotto");
					Date d_data = sdf.parse(ht.get("data_giac"));
					
					if (isDataOk(d_data))
						for (PPG_ProdottoDatiPremio dato : al_dati_prod)
							if (dato.getCodice().equals(codice))
								dato.addGiacenza(sdf.format(d_data), metodi.approssimaDouble(
										Double.parseDouble(ht.get("qta").replace(",", ".")), 2));
				}
		}
		catch (SQLException | ParseException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getGiacenzeProdottoPolveri in PPG_ShowDataTablePremioController");
			
			if (ex instanceof SQLException)
				netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
			else
				netLogger.addExceptionLogString(LogType.SQL_PARSE_EXC, ex, sql_select);
		}
	}
	
	private boolean isDataOk(Date data_giac)
	{
		Calendar cal_data = Calendar.getInstance();
		
		cal_data.setTime(data_giac);
		
		return cal_data.get(Calendar.YEAR) != getCurrentYear() || cal_data.get(Calendar.MONTH) != getCurrentMonth();
	}
	
	private void getGiacenzeProdottoLiquidi(int anno)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String s_in_prod = "";
			
			for (PPG_ProdottoDatiPremio prodotto : al_dati_prod)
				if (prodotto.getStatoFisico().equals("liquido"))
				{
					if (s_in_prod.isEmpty())
						s_in_prod = "'" + prodotto.getCodice() + "'";
					else
						s_in_prod += ",'" + prodotto.getCodice() + "'";
				}
			
			String sql_select = "SELECT codice_prodotto, data_giacenza, qta "
					+ "FROM prodotti_giacenza_new "
					+ "WHERE codice_prodotto IN (" + s_in_prod + ") "
					+ "AND data_giacenza >= '" + anno + "-01-01' "
					+ "AND data_giacenza <= '" + anno + "-12-31' "
					+ "ORDER BY data_giacenza";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			if (!al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
				{
					String codice = tm_res.get("codice_prodotto");
					String s_data = tm_res.get("data_giacenza");
					Date d_data = sdf.parse(s_data);
					double qta = metodi.approssimaDouble(Double.parseDouble(tm_res.get("qta").replace(",", ".")), 2);
					
					if (isDataOk(d_data))
						for (PPG_ProdottoDatiPremio dato : al_dati_prod)
							if (dato.getCodice().equals(codice))
							{
								String s_data_start = getDataInizioMese(d_data);
								String s_data_end = getDataFineMese(d_data);
								String sql_select_aperti = "SELECT SUM(peso_lotto) "
										+ "FROM prodotti_uso_cc "
										+ "WHERE id_prodotto = '" + dato.getCodice() + "' "
										+ "AND data_inserimento >= '" + s_data_start + " 00:00:00' "
										+ "AND data_inserimento <= '" + s_data_end + " 23:59:59' "
										+ "GROUP BY id_prodotto";
								Vector<Hashtable<String, String>> v_res_aperti = con.getResult(sql_select_aperti);
								double tot_aperti = 0;
								
								if (!v_res_aperti.isEmpty())
									tot_aperti = Double.parseDouble(v_res_aperti.get(0).get("SUM(peso_lotto)").replace(",", "."));
								
								dato.addArrivo(sdf.format(d_data), metodi.approssimaDouble(tot_aperti, 2));
								dato.addGiacenza(sdf.format(d_data), qta);
							}
				}
			
			con.close();
		}
		catch (SQLException | ParseException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getGiacenzeProdottoLiquidi in PPG_ShowDataTablePremioController");
			
			if (ex instanceof SQLException)
				netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
			else
				netLogger.addExceptionLogString(LogType.SQL_PARSE_EXC, ex, "");
		}
	}
	
	private String getPrecMonth(String s)
	{
		Calendar c = Calendar.getInstance();
		
		try
		{
			c.setTime(sdf.parse(s));
		}
		catch (ParseException ignored) { }
		
		c.set(Calendar.MONTH, c.get(Calendar.MONTH) - 1);
		
		return sdf.format(c.getTime());
	}
	
	private String getDataInizioMese(Date d)
	{
		String s_data = sdf.format(d);
		
		return s_data.split("-")[0] + "-" + s_data.split("-")[1] + "-1";
	}
	
	private String getDataFineMese(Date d)
	{
		Calendar c = Calendar.getInstance();
		
		c.setTime(d);
		c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
		
		return sdf.format(c.getTime());
	}
	
	private Double getGiacByMeseLiquidi(String mese, String codice)
	{
		Double out = null;
		String sql_select = "SELECT SUM(qta) "
				+ "FROM prodotti_giacenza_new "
				+ "WHERE codice_prodotto = '" + codice + "' "
				+ "AND data_giacenza = '" + mese + "' ";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> al_res = con.getResult(sql_select);
			
			con.close();
			
			if (!al_res.isEmpty())
			{
				Hashtable<String, String> tm_res = al_res.get(0);
				String qta = tm_res.get("SUM(qta)");
				
				if (qta != null)
					out = metodi.approssimaDouble(Double.parseDouble(qta.replace(",", ".")), 2);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getGiacByMeseLiquidi in PPG_ShowDataTablePremioController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
		
		return out;
	}
	
	private ArrayList<Integer> getPremi()
	{
		ArrayList<Integer> al_out = new ArrayList<>();
		
		for (PPG_ProdottoDatiPremio dato : al_dati_prod)
			if (!al_out.contains(dato.getPremio()))
				al_out.add(dato.getPremio());
		
		Collections.sort(al_out);
		
		return al_out;
	}
	
	private TreeMap<Integer, Vector> composeTmRighe()
	{
		int counter = 0;
		TreeMap<Integer, Vector> tm_righe = new TreeMap<>();
		
		for (PPG_ProdottoDatiPremio dato : al_dati_prod)
		{
			Vector v_row = new Vector();
			
			v_row.add(dato.getCodice());
			v_row.add(dato.getNome());
			
			for (int i = 0; i < 12; i++)
				v_row.add("");
			
			TreeMap<String, Double> tm_giac = dato.getTmGiacenzaMese();
			
			if (!tm_giac.isEmpty())
			{
				if (dato.getStatoFisico().equals("polvere"))
				{
					for (Map.Entry<String, Double> entry : tm_giac.entrySet())
					{
						int mese = getMeseByData(entry.getKey());
						double giac_attuale = metodi.approssimaDouble(entry.getValue(), 2);
						
						v_row.set(mese + 1, giac_attuale + "");
					}
				}
				else if (dato.getStatoFisico().equals("liquido"))
				{
					TreeMap<String, Double> tm_arrivi = dato.getTmArriviMese();
					
					for (Map.Entry<String, Double> entry : tm_giac.entrySet())
					{
						int mese = getMeseByData(entry.getKey());
						Double arrivo = 0d;
						
						if (tm_arrivi != null && !tm_arrivi.isEmpty() && tm_arrivi.get(entry.getKey()) != null)
							arrivo = tm_arrivi.get(entry.getKey());
						
						Double giac_attuale = entry.getValue();
						Double giac_precedente = tm_giac.get(getPrecMonth(entry.getKey()));
						
						if (giac_precedente == null)
							giac_precedente = getGiacByMeseLiquidi(getPrecMonth(entry.getKey()), dato.getCodice());
						
						if (mese == 2 && getCurrentYear() == 2018)
							v_row.set(mese + 1, "");
						else
						{
							if (giac_precedente == null)
								v_row.set(mese + 1, "");
							else
							{
								double giac = giac_precedente + arrivo - giac_attuale;
								
								v_row.set(mese + 1, metodi.approssimaDouble(giac, 2) + "");
							}
						}
					}
				}
			}
			
			v_row.add(dato.getPremio());
			
			tm_righe.put(counter, v_row);
			
			counter++;
		}
		
		return tm_righe;
	}
	
	private ArrayList<Integer> getVectorIndexPremio(TreeMap<Integer, Vector> tm, int premio)
	{
		ArrayList<Integer> al_out = new ArrayList<>();
		
		for (Map.Entry<Integer, Vector> entry : tm.entrySet())
		{
			Vector v = entry.getValue();
			
			if ((int) v.get(v.size() - 1) == premio)
				al_out.add(entry.getKey());
		}
		
		Collections.sort(al_out);
		
		return al_out;
	}
	
	private double getSommaMesi(ArrayList<String> al_mesi)
	{
		int out = 0;
		
		for (String s : al_mesi)
			if (!s.equals(""))
				out += Double.parseDouble(s);
		
		return metodi.approssimaDouble(out, 2);
	}
	
	private String getSommaMeseCella(String s_cella, String s_val)
	{
		s_cella = s_cella.trim();
		s_val = s_val.trim();
		
		if (s_cella.isEmpty() && s_val.isEmpty())
			return "";
		
		if (s_cella.isEmpty() && !s_val.isEmpty())
			return s_val;
		
		if (!s_cella.isEmpty() && s_val.isEmpty())
			return s_cella;
		
		if (!s_cella.isEmpty() && !s_val.isEmpty())
		{
			double i_cella = Double.parseDouble(s_cella);
			double i_val = Double.parseDouble(s_val);
			
			return Double.toString(metodi.approssimaDouble(i_cella + i_val, 2));
		}
		
		return "";
	}
	
	private void insertDatiTable()
	{
		ArrayList<PPG_TableTRow> al_row = new ArrayList<>();
		TreeMap<Integer, Vector> tm_righe = composeTmRighe();
		ArrayList<Integer> al_premi = getPremi();
		TreeMap<Integer, ArrayList<Integer>> tm_premio2riga = new TreeMap<>();
		
		for (Integer i_premio : al_premi)
			tm_premio2riga.put(i_premio, getVectorIndexPremio(tm_righe, i_premio));
		
		for (Map.Entry<Integer, ArrayList<Integer>> entry : tm_premio2riga.entrySet())
		{
			ArrayList<Integer> al_indici_righe = entry.getValue();
			double totale_riga = 0;
			StringBuilder s_codice = new StringBuilder();
			StringBuilder s_nome = new StringBuilder();
			String s_gennaio = "";
			String s_febbraio = "";
			String s_marzo = "";
			String s_aprile = "";
			String s_maggio = "";
			String s_giugno = "";
			String s_luglio = "";
			String s_agosto = "";
			String s_settembre = "";
			String s_ottobre = "";
			String s_novembre = "";
			String s_dicembre = "";
			
			if (al_indici_righe.size() == 1)
			{
				Vector v = tm_righe.get(al_indici_righe.get(0));
				
				s_codice = new StringBuilder((String) v.get(0));
				s_nome = new StringBuilder((String) v.get(1));
				s_gennaio = (String) v.get(2);
				s_febbraio = (String) v.get(3);
				s_marzo = (String) v.get(4);
				s_aprile = (String) v.get(5);
				s_maggio = (String) v.get(6);
				s_giugno = (String) v.get(7);
				s_luglio = (String) v.get(8);
				s_agosto = (String) v.get(9);
				s_settembre = (String) v.get(10);
				s_ottobre = (String) v.get(11);
				s_novembre = (String) v.get(12);
				s_dicembre = (String) v.get(13);
				
				ArrayList<String> al_mesi = new ArrayList<>();
				
				al_mesi.add(s_gennaio);
				al_mesi.add(s_febbraio);
				al_mesi.add(s_marzo);
				al_mesi.add(s_aprile);
				al_mesi.add(s_maggio);
				al_mesi.add(s_giugno);
				al_mesi.add(s_luglio);
				al_mesi.add(s_agosto);
				al_mesi.add(s_settembre);
				al_mesi.add(s_ottobre);
				al_mesi.add(s_novembre);
				al_mesi.add(s_dicembre);
				
				totale_riga = getSommaMesi(al_mesi);
			}
			else if (!al_indici_righe.isEmpty())
			{
				for (int i = 0; i < al_indici_righe.size(); i++)
				{
					Vector v = tm_righe.get(al_indici_righe.get(i));
					String s_codice_temp = (String) v.get(0);
					String s_nome_temp = (String) v.get(1);
					String s_gennaio_temp = (String) v.get(2);
					String s_febbraio_temp = (String) v.get(3);
					String s_marzo_temp = (String) v.get(4);
					String s_aprile_temp = (String) v.get(5);
					String s_maggio_temp = (String) v.get(6);
					String s_giugno_temp = (String) v.get(7);
					String s_luglio_temp = (String) v.get(8);
					String s_agosto_temp = (String) v.get(9);
					String s_settembre_temp = (String) v.get(10);
					String s_ottobre_temp = (String) v.get(11);
					String s_novembre_temp = (String) v.get(12);
					String s_dicembre_temp = (String) v.get(13);
					
					if (i == 0)
					{
						s_codice.append(s_codice_temp);
						s_nome.append(s_nome_temp);
						s_gennaio = s_gennaio_temp;
						s_febbraio = s_febbraio_temp;
						s_marzo = s_marzo_temp;
						s_aprile = s_aprile_temp;
						s_maggio = s_maggio_temp;
						s_giugno = s_giugno_temp;
						s_luglio = s_luglio_temp;
						s_agosto = s_agosto_temp;
						s_settembre = s_settembre_temp;
						s_ottobre = s_ottobre_temp;
						s_novembre = s_novembre_temp;
						s_dicembre = s_dicembre_temp;
					}
					else
					{
						if (!s_codice.toString().contains(s_codice_temp))
							s_codice.append("\n").append(s_codice_temp);
						
						if (!s_nome.toString().contains(s_nome_temp))
							s_nome.append("\n").append(s_nome_temp);
						
						s_gennaio = getSommaMeseCella(s_gennaio, s_gennaio_temp);
						s_febbraio = getSommaMeseCella(s_febbraio, s_febbraio_temp);
						s_marzo = getSommaMeseCella(s_marzo, s_marzo_temp);
						s_aprile = getSommaMeseCella(s_aprile, s_aprile_temp);
						s_maggio = getSommaMeseCella(s_maggio, s_maggio_temp);
						s_giugno = getSommaMeseCella(s_giugno, s_giugno_temp);
						s_luglio = getSommaMeseCella(s_luglio, s_luglio_temp);
						s_agosto = getSommaMeseCella(s_agosto, s_agosto_temp);
						s_settembre = getSommaMeseCella(s_settembre, s_settembre_temp);
						s_ottobre = getSommaMeseCella(s_ottobre, s_ottobre_temp);
						s_novembre = getSommaMeseCella(s_novembre, s_novembre_temp);
						s_dicembre = getSommaMeseCella(s_dicembre, s_dicembre_temp);
					}
					
					ArrayList<String> al_mesi = new ArrayList<>();
					
					al_mesi.add(s_gennaio_temp);
					al_mesi.add(s_febbraio_temp);
					al_mesi.add(s_marzo_temp);
					al_mesi.add(s_aprile_temp);
					al_mesi.add(s_maggio_temp);
					al_mesi.add(s_giugno_temp);
					al_mesi.add(s_luglio_temp);
					al_mesi.add(s_agosto_temp);
					al_mesi.add(s_settembre_temp);
					al_mesi.add(s_ottobre_temp);
					al_mesi.add(s_novembre_temp);
					al_mesi.add(s_dicembre_temp);
					
					totale_riga += getSommaMesi(al_mesi);
				}
			}
			
			PPG_TableTRow row = new PPG_TableTRow();
			
			row.setCodice(s_codice.toString());
			row.setNome(s_nome.toString());
			row.setGennaio(s_gennaio);
			row.setFebbraio(s_febbraio);
			row.setMarzo(s_marzo);
			row.setAprile(s_aprile);
			row.setMaggio(s_maggio);
			row.setGiugno(s_giugno);
			row.setLuglio(s_luglio);
			row.setAgosto(s_agosto);
			row.setSettembre(s_settembre);
			row.setOttobre(s_ottobre);
			row.setNovembre(s_novembre);
			row.setDicembre(s_dicembre);
			row.setTotale(Double.toString(totale_riga));
			
			al_row.add(row);
		}
		
		jt_view_data.getItems().clear();
		
		ObservableList<PPG_TableTRow> data = FXCollections.observableArrayList(al_row);
		
		jt_view_data.setItems(data);
	}
	
	@FXML
	private void annoSelectionChange(ActionEvent event)
	{
		String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
		
		if (sel_anno == null)
			return;
		
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			al_dati_prod = new ArrayList<>();
			
			getDatiProdotti();
			getGiacenzeProdottoLiquidi(Integer.parseInt(sel_anno));
			getGiacenzeProdottoPolveri(Integer.parseInt(sel_anno));
			insertDatiTable();
			
			loadingWindow.dispose();
		});
	}
}