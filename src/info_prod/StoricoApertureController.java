package info_prod;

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
import java.time.LocalDateTime;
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
			String sql_select = "SELECT lotto, peso_lotto, data_inserimento, data_fine " +
					"FROM prodotti_uso_cc " +
					"WHERE id_prodotto = '" + codiceProdotto + "' " +
					"AND codice_fornitore = '" + codiceFornitore + "' " +
					"ORDER BY data_inserimento";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
		    
		    con.close();
		    
		    if (al_res != null && !al_res.isEmpty())
		    	for (TreeMap<String, String> tm_res : al_res)
			    {
				    StoricoApertureDati sad = getStoricoApertureDati(tm_res.get("lotto"));
				    
				    sad.setKgAperti(sad.getKgAperti() + Integer.parseInt(tm_res.get("peso_lotto")));
				
				    LocalDateTime ld_inserimento = sad.getDataApertura();
				    LocalDateTime ld_ins_db = dateFunction.string2LocalDateTime(
				    		tm_res.get("data_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
				    
				    if (ld_inserimento == null || ld_ins_db.isBefore(ld_inserimento))
				    	sad.setDataApertura(ld_ins_db);
				    
				    if (tm_res.get("data_fine") == null)
					    sad.setDataFine(null);
				    else
				    {
					    LocalDateTime ld_fine = sad.getDataFine();
					    LocalDateTime ld_fine_db = dateFunction.string2LocalDateTime(
							    tm_res.get("data_fine").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
					    
					    if (ld_fine == null || ld_fine_db.isAfter(ld_fine))
					    	sad.setDataFine(ld_fine_db);
				    }
				    
				    addOrReplaceClass(sad);
			    }
		    
		    al_dati.sort(Comparator.comparing(StoricoApertureDati::getDataApertura));
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
		}
	}
	
	private StoricoApertureDati getStoricoApertureDati(String lotto)
	{
		for (StoricoApertureDati storicoApertureDati : al_dati)
			if (storicoApertureDati.getLotto().equals(lotto))
				return storicoApertureDati;
		
		StoricoApertureDati sad = new StoricoApertureDati();
		
		sad.setLotto(lotto);
		
		return sad;
	}
	
	private void addOrReplaceClass(StoricoApertureDati sad)
	{
		int index2remove = -1;
		
		for (int i = 0; i < al_dati.size(); i++)
			if (al_dati.get(i).getLotto().equals(sad.getLotto()))
			{
				index2remove = i;
				
				break;
			}
		
		if (index2remove >= 0)
			al_dati.remove(index2remove);
		
		al_dati.add(sad);
	}
	
	public boolean areAperturePresenti()
	{
		return !al_dati.isEmpty();
	}
}