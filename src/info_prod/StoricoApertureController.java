package info_prod;

import device.utils.CustomLogger;
import info_prod.beans.StoricoApertureDati;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import jfx_table_row.StoricoApertureTRow;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.*;

public class StoricoApertureController implements Initializable
{
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	private DateFunction dateFunction = DateFunction.getInstance();
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String codiceProdotto = "";
	private String codiceFornitore = "";
	private ArrayList<StoricoApertureDati> al_dati = new ArrayList<>();
	
	@FXML
	private TableView<StoricoApertureTRow> jt_storico;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colLotto;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colPosizione;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colKgAperti;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colDataApertura;
	@FXML
	private TableColumn<StoricoApertureTRow, String> colDataFine;
	
	@Override
	public void initialize(URL location, ResourceBundle resources) { }
	
	public void initView(String codiceProdotto, String codiceFornitore)
	{
		this.codiceProdotto = codiceProdotto;
		this.codiceFornitore = codiceFornitore;
		
		initTable();
		loadDati();
		insertTableDati();
	}
	
	private void initTable()
	{
		jt_storico.getItems().clear();
		jt_storico.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		
		colLotto.setCellValueFactory(new PropertyValueFactory<>("lotto"));
		colPosizione.setCellValueFactory(new PropertyValueFactory<>("collocazione"));
		colKgAperti.setCellValueFactory(new PropertyValueFactory<>("kgAperti"));
		colDataApertura.setCellValueFactory(new PropertyValueFactory<>("dataApertura"));
		colDataFine.setCellValueFactory(new PropertyValueFactory<>("dataFine"));
	}
	
	private void insertTableDati()
	{
		ArrayList<StoricoApertureTRow> al_data = new ArrayList<>();
		DecimalFormat formatter = (DecimalFormat) NumberFormat.getInstance(Locale.ITALIAN);
		DecimalFormatSymbols symbols = formatter.getDecimalFormatSymbols();
		
		symbols.setGroupingSeparator('.');
		formatter.setDecimalFormatSymbols(symbols);
		
		for (StoricoApertureDati sad : al_dati)
		{
			StoricoApertureTRow sadtr = new StoricoApertureTRow();
			
			sadtr.setLotto(sad.getLotto());
			sadtr.setCollocazione(sad.getCollocazione());
			sadtr.setKgAperti(formatter.format(sad.getKgAperti()));
			sadtr.setDataApertura(dateFunction.localDateTime2String(sad.getDataApertura(), "yyyy-MM-dd HH:mm:ss"));
			sadtr.setDataFine(dateFunction.localDateTime2String(sad.getDataFine(), "yyyy-MM-dd HH:mm:ss"));
			
			al_data.add(sadtr);
		}
		
		jt_storico.setItems(FXCollections.observableArrayList(al_data));
	}
	
	private void loadDati()
	{
		try
		{
		    ConnessionePG con = new ConnessionePG(dbTifas);
		    String sql_select = "SELECT lotto, collocazione, SUM(peso_lotto), MIN(data_inserimento), " +
				    "CASE WHEN MAX(CASE WHEN data_fine IS NULL THEN 1 ELSE 0 END) = 0 " +
				    "THEN MAX(data_fine) END " +
				    "FROM prodotti_uso_cc " +
				    "WHERE id_prodotto = '" + codiceProdotto + "' " +
				    "AND codice_fornitore = '" + codiceFornitore + "' " +
				    "GROUP BY lotto, collocazione " +
				    "ORDER BY MIN(data_inserimento)";
		    System.out.println(sql_select);
		    Vector<String> v_par = new Vector<>();
		    
		    v_par.add("lotto");
		    v_par.add("collocazione");
		    v_par.add("peso_lotto");
		    v_par.add("data_inserimento");
		    v_par.add("data_fine");
		    Vector<Hashtable<String, String>> v_res = con.getResult(sql_select, v_par);
		    
		    con.close();
		    
		    if (v_res != null && !v_res.isEmpty())
		    	for (Hashtable<String, String> ht_res : v_res)
			    {
				    StoricoApertureDati sad = new StoricoApertureDati();
				    
				    sad.setLotto(ht_res.get("lotto"));
				    sad.setCollocazione(ht_res.get("collocazione"));
				    sad.setKgAperti(Integer.parseInt(ht_res.get("peso_lotto")));
				    
				    if (ht_res.get("data_inserimento") != null)
					    sad.setDataApertura(dateFunction.string2LocalDateTime(
							    ht_res.get("data_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss"));
				    
				    if (ht_res.get("data_fine") != null)
				    	sad.setDataFine(dateFunction.string2LocalDateTime(
							    ht_res.get("data_fine").split("\\.")[0], "yyyy-MM-dd HH:mm:ss"));
				    
				    al_dati.add(sad);
			    }
		    
		    al_dati.sort(Comparator.comparing(StoricoApertureDati::getDataApertura));
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
	}
	
	public boolean areAperturePresenti()
	{
		return !al_dati.isEmpty();
	}
}