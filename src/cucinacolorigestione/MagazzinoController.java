package cucinacolorigestione;

import fornitore.beans.Fornitore;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import jfx_table_row.MagazzinoTRow;
import metodiFX.utils.AutoCompleteCBoxListener;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import sing.FornitoreSing;
import sing.ListaProdottiSing;

import java.net.URL;
import java.sql.SQLException;
import java.util.*;

public class MagazzinoController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final Metodi met = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	
	@FXML
	private Button jb_cerca;
	@FXML
	private ComboBox<String> jb_fornitore;
	@FXML
	private TextField jtf_prodotto;
	@FXML
	private TableView<MagazzinoTRow> jt_view_dati;
	@FXML
	private TableColumn<MagazzinoTRow, String> colCodice;
	@FXML
	private TableColumn<MagazzinoTRow, String> colNome;
	@FXML
	private TableColumn<MagazzinoTRow, String> colFornitore;
	@FXML
	private TableColumn<MagazzinoTRow, String> colGiacAttuale;
	@FXML
	private TableColumn<MagazzinoTRow, String> colScortaMin;
	@FXML
	private TableColumn<MagazzinoTRow, String> colConsumoMedio;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		new AutoCompleteCBoxListener(jb_fornitore);
		
		setComboBoxFornitori();
		initTableView();
		getGiacenzaMagazzino();
	}
	
	private void setComboBoxFornitori()
	{
		jb_fornitore.getItems().clear();
		jb_fornitore.getItems().add("");
		
		ArrayList<String> al_fornitori = new ArrayList<>();
		
		for (Fornitore fornitore : FornitoreSing.getInstance(false).getListaFornitori())
			if (!al_fornitori.contains(fornitore.getNome()))
				al_fornitori.add(fornitore.getNome());
		
		Collections.sort(al_fornitori);
		
		for (String s : al_fornitori)
			jb_fornitore.getItems().add(s);
	}
	
	private void initTableView()
	{
		jt_view_dati.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_view_dati.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
		colGiacAttuale.setCellValueFactory(new PropertyValueFactory<>("giacAttuale"));
		colScortaMin.setCellValueFactory(new PropertyValueFactory<>("scortaMin"));
		colConsumoMedio.setCellValueFactory(new PropertyValueFactory<>("consMedioMensile"));
	}
	
	@FXML
	private void cercaBtnClick(MouseEvent event)
	{
		jt_view_dati.getItems().clear();
		getGiacenzaMagazzino();
		
	}
	
	private void getGiacenzaMagazzino()
	{
		Vector<String> v_par_g = new Vector<>();
		v_par_g.add("id");
		v_par_g.add("giacenza");
		v_par_g.add("fornitore");
		
		
		String codice_prodotto_filtro = jtf_prodotto.getText();
		
		if (codice_prodotto_filtro != null && !codice_prodotto_filtro.isEmpty())
			codice_prodotto_filtro = codice_prodotto_filtro.trim().replaceAll(" +", " ").trim().toUpperCase();
		else
			codice_prodotto_filtro = "";
		
		ArrayList<String> al_filtro_codice = new ArrayList<>(Arrays.asList(codice_prodotto_filtro.split(" ")));
		String s_filtro_codice = String.join("%", al_filtro_codice);
		
		String s_sql_giacenza = "SELECT a.codice_prodotto, "
				+ " SUM(a.numero_lotti*a.peso_lotto), a.codice_fornitore  "
				
				+ "FROM prodotti_magazzino a "
				 + " LEFT OUTER JOIN archivio_prodotti b ON a.codice_prodotto = b.codice "
				 + " INNER JOIN archivio_prodotti2fornitore c ON c.codice_prodotto = a.codice_prodotto"
			     // MG  archivio_prodotti2fornitore   
			     +  " INNER JOIN fornitore f ON c.codice_fornitore = f.codice  WHERE 1=1 AND c.attivo = 't' ";
		
		if (!codice_prodotto_filtro.isEmpty())
			s_sql_giacenza += " AND  (b.nome LIKE '%" + s_filtro_codice + "%' OR "
					+ "b.codice LIKE '%" + s_filtro_codice + "%')";
		
		if (jb_fornitore.getSelectionModel().getSelectedItem() != null &&
				!jb_fornitore.getSelectionModel().getSelectedItem().isEmpty())
			s_sql_giacenza = s_sql_giacenza + " AND f.nome = '"
					+ jb_fornitore.getSelectionModel().getSelectedItem() + "' ";
		
		
		s_sql_giacenza += " GROUP BY a.codice_prodotto, a.codice_fornitore "
				+ " ORDER BY a.codice_prodotto";
		
		Hashtable<String, String> ht_giacenza = new Hashtable<>();
		
		try
		{
			ConnessionePG con_g = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res_g = con_g.getResult(s_sql_giacenza, v_par_g);
			
			con_g.close();
			
			for (Hashtable<String, String> ht_temp : v_res_g)
			{
				String s_codice = ht_temp.get("id");
				String codice_fornitore = ht_temp.get("fornitore");
				String s_g = ht_temp.get("giacenza");
				
				ht_giacenza.put(s_codice + ";" + codice_fornitore, s_g);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getGiacenzaMagazzino in MagazzinoController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, s_sql_giacenza);
		}
		
		Calendar cal_start_cc = new GregorianCalendar(2013, 8, 1);
		Calendar cal_now = new GregorianCalendar();
		Calendar cal_start;
		
		String s_data_start = "";
		double d_mesi = 10.5;
		
		long dallaDataMilliSecondi = cal_start_cc.getTimeInMillis();
		long allaDataMilliSecondi = cal_now.getTimeInMillis();
		long millisecondiFraDueDate
				= allaDataMilliSecondi - dallaDataMilliSecondi;
		// conversione in giorni con la divisione intera
		double giorniFraDueDate_DivInt = (double)millisecondiFraDueDate / 86400000;
		
		if (giorniFraDueDate_DivInt > 365.0)
		{
			cal_start = cal_now;
			cal_start.add(Calendar.YEAR, -1);
			s_data_start = met.getCalToString(cal_start);
		}
		else
		{
			giorniFraDueDate_DivInt = giorniFraDueDate_DivInt - 15;
			d_mesi = giorniFraDueDate_DivInt / 30;
			s_data_start = "2013-09-01";
		}
		
		Vector<String> v_par = new Vector<>();
		v_par.add("id");
		v_par.add("nome");
		v_par.add("fornitore");
		v_par.add("codice_for");
		v_par.add("scorta minima");
		v_par.add("consumo");
		
		String s_sql = "SELECT ap.codice, ap.nome, f.nome, f.codice, ap.scorta_min, SUM(cc.peso_lotto)"
				+ " FROM prodotti_uso_cc cc, archivio_prodotti ap, "
				+ " archivio_prodotti2fornitore ap2f, fornitore f "
				+ " WHERE ap.codice = ap2f.codice_prodotto "
				+ " AND ap2f.codice_fornitore = f.codice "
				+ " AND ap2f.codice_prodotto = cc.id_prodotto "
				+ " AND ap2f.codice_fornitore = cc.codice_fornitore "
				+ " AND cc.data_inserimento > '" + s_data_start + "' "
				// MG  archivio_prodotti2fornitore   
				+ " AND ap2f.attivo = 't' ";
		

		
		if (!codice_prodotto_filtro.isEmpty())
			s_sql = s_sql + " AND (ap.nome LIKE '%" + s_filtro_codice + "%' OR "
					+ "ap.codice LIKE '%" + s_filtro_codice + "%')";
		
		if (jb_fornitore.getSelectionModel().getSelectedItem() != null &&
				!jb_fornitore.getSelectionModel().getSelectedItem().isEmpty())
			s_sql = s_sql + " AND f.nome = '"
					+ jb_fornitore.getSelectionModel().getSelectedItem() + "' ";
		
		s_sql = s_sql + " GROUP BY ap.codice,ap.nome,f.nome, ap.scorta_min, f.codice"
				+ " ORDER BY ap.codice, ap.nome, f.nome";
		
		try
		{
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = conPG.getResult(s_sql, v_par);
			
			conPG.close();
			
			ArrayList<MagazzinoTRow> al_data = new ArrayList<>();
			
			if (!v_res.isEmpty())
				for (Hashtable<String, String> ht_temp : v_res)
				{
					String s_g = ht_giacenza.get(ht_temp.get("id") + ";" + ht_temp.get("codice_for"));
					double i_cons_periodo = met.approssimaDouble(Double.parseDouble(ht_temp.get("consumo")), 2);
					double d_consumo_medio = met.approssimaDouble(i_cons_periodo / d_mesi, 2);
					int i_consumo_medio = 0;
					int i_scorta_min = 0;
					
					if (d_consumo_medio >= 100)
						i_consumo_medio = met.approssimaIntero(d_consumo_medio, 5);
					else
						i_consumo_medio = met.approssimaIntero(d_consumo_medio, 1);
					
					try
					{
						i_scorta_min = Integer.parseInt(ht_temp.get("scorta minima"));
						i_scorta_min = i_scorta_min * 25;
					}
					catch (NumberFormatException ignored) { }
					
					try
					{
						if (s_g.equals("null"))
							s_g = "0";
					}
					catch (NullPointerException e)
					{
						s_g = "0";
					}
					
					MagazzinoTRow mtr = new MagazzinoTRow();
					
					mtr.setCodice(ht_temp.get("id"));
					mtr.setNome(ht_temp.get("nome"));
					mtr.setFornitore(ht_temp.get("fornitore"));
					mtr.setGiacAttuale(met.approssima(Double.parseDouble(s_g), 2));
					mtr.setScortaMin(Integer.toString(i_scorta_min));
					mtr.setConsMedioMensile(Integer.toString(i_consumo_medio));
					
					al_data.add(mtr);
				}
			
			for (Map.Entry<String, String> entry : ht_giacenza.entrySet())
			{
				String codice_prod = entry.getKey().split(";")[0];
				String fornitore = FornitoreSing.getInstance(false).getFornitoreByCodice(entry.getKey().split(";")[1]).getNome();
				String s_g = entry.getValue();
				boolean trovato = false;
				
				for (MagazzinoTRow row : al_data)
				{
					if (row.getCodice().equals(codice_prod) && row.getFornitore().equals(fornitore))
					{
						trovato = true;
						
						break;
					}
				}
				
				if (!trovato)
				{
					
					MagazzinoTRow mtr = new MagazzinoTRow();
					
					mtr.setCodice(codice_prod);
					mtr.setNome(ListaProdottiSing.getInstance().getProdottoByCodici(codice_prod, entry.getKey().split(";")[1]).getNome());
					mtr.setFornitore(fornitore);
					mtr.setGiacAttuale(met.approssima(Double.parseDouble(s_g), 2));
					mtr.setScortaMin("0");
					mtr.setConsMedioMensile("0");
					
					al_data.add(mtr);
				}
			}
			
			al_data.sort(Comparator.comparing(MagazzinoTRow::getCodice).thenComparing(MagazzinoTRow::getNome).thenComparing(MagazzinoTRow::getFornitore));
			
			ObservableList<MagazzinoTRow> data = FXCollections.observableArrayList(al_data);
			
			jt_view_dati.setItems(data);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getGiacenzaMagazzino in MagazzinoController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, s_sql);
		}
	}
}