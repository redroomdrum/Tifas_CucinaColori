package prodotti_zdhc;

import info_prod.beans.StoricoApertureDati;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.ProdottiZdhcTRow;
import jfx_table_row.StoricoApertureTRow;
import metodiFX.login.beans.UserData;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import metodiFX.login.singleton.UserSing;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

public class InsModZhdcController implements Initializable
{
	private static final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final Metodi metodi = new Metodi();
	private static final NetLogger netLogger = NetLogger.getInstance();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
	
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
	
	private String codiceProdotto = "";
	private String codiceFornitore = "";
	private Integer data_livello = -1;
	private ArrayList<StoricoApertureDati> al_dati = new ArrayList<>();
	
	@FXML
	private Label jl_codice ;
	@FXML
	private Label jl_nome;
	@FXML
	private Label jl_fornitore;
	@FXML
	private TextField jtf_vincolo;
	@FXML
	private CheckBox jchek_uso;
	@FXML
	private Button 	jb_salva;


	@FXML
	private ComboBox<String> jcbLivello;

	@FXML
	private CheckBox jcheckGRS;

	@FXML
	private CheckBox jcheckGOTS;

	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{

	}
	
	public void initView(ProdottiZdhcTRow data)
	{
		//dataView = data;
		//setGui();
		codiceProdotto = data.getCodice();
		codiceFornitore = data.getCodiceFornitore();
		if(data.getZdhc() != null && !data.getZdhc().isEmpty()){
			data_livello = Integer.parseInt(data.getZdhc());
		}
		jchek_uso.setSelected(data.getInUso());
		jchek_uso.setDisable(true);
		jl_codice.setText("Codice: " + data.getCodice());
		jl_nome.setText("Nome: " + data.getNome());
		jl_fornitore.setText("Fornitore: " + data.getFornitore());

		jtf_vincolo.setText(data.getVincolo());
		initTable();
		loadDati();
		insertTableDati();


		jcbLivello.getItems().add("0");
		jcbLivello.getItems().add("1");
		jcbLivello.getItems().add("3");

		jcbLivello.getSelectionModel().select(data.getZdhc());
		jcbLivello.setVisible(true);


		jcheckGOTS.setSelected( data.isGOTS() );
		jcheckGRS.setSelected( data.isGRS() );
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
	
	
	private void loadDati()
	{
		String sql_select = "SELECT lotto, collocazione, peso_lotto, data_inserimento, data_fine " +
				"FROM prodotti_uso_cc " +
				"WHERE id_prodotto = '" + codiceProdotto + "' " +
				"AND codice_fornitore = '" + codiceFornitore + "' " +
				"ORDER BY data_inserimento";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
			{
				TreeMap<String, ArrayList<StoricoApertureDati>> tm_temp = new TreeMap<>();
				String curr_check = "";
				
				for (TreeMap<String, String> tm_res : al_res)
				{
					String lotto = tm_res.get("lotto");
					String collocazione = tm_res.get("collocazione");
					String map_key = lotto + ";" + collocazione;
					boolean replace = false;
					StoricoApertureDati storicoApertureDati = new StoricoApertureDati();
					
					if (curr_check.equals(map_key))
					{
						replace = true;
						
						storicoApertureDati = tm_temp.get(map_key) == null || tm_temp.get(map_key).isEmpty() ?
								new StoricoApertureDati() :
								tm_temp.get(map_key).get(tm_temp.get(map_key).size() - 1);
					}
					
					storicoApertureDati.setLotto(lotto);
					storicoApertureDati.setCollocazione(collocazione);
					storicoApertureDati.addKgAperti(metodi.approssimaDouble(Double.parseDouble(tm_res.get("peso_lotto")), 2));
					
					if (tm_res.get("data_inserimento") != null)
					{
						LocalDateTime ld_ins = dateFunction.string2LocalDateTime(tm_res.get("data_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
						
						if (storicoApertureDati.getDataApertura() == null || storicoApertureDati.getDataApertura().isAfter(ld_ins))
							storicoApertureDati.setDataApertura(ld_ins);
					}
					
					if (tm_res.get("data_fine") != null)
					{
						LocalDateTime ld_fine = dateFunction.string2LocalDateTime(tm_res.get("data_fine").split("\\.")[0], "yyyy-MM-dd HH:mm:ss");
						
						if (storicoApertureDati.getDataFine() == null || storicoApertureDati.getDataFine().isBefore(ld_fine))
							storicoApertureDati.setDataFine(ld_fine);
					}
					else
						storicoApertureDati.setDataFine(null);
					
					curr_check = map_key;
					
					ArrayList<StoricoApertureDati> al_add = tm_temp.getOrDefault(map_key, new ArrayList<>());
					
					if (replace)
						if (!al_add.isEmpty())
							al_add.remove(al_add.size() - 1);
					
					al_add.add(storicoApertureDati);
					
					tm_temp.put(map_key, al_add);
				}
				
				al_dati = new ArrayList<>();
				
				for (Map.Entry<String, ArrayList<StoricoApertureDati>> entry : tm_temp.entrySet())
					al_dati.addAll(entry.getValue());
			}
			
			al_dati.sort(Comparator.comparing(StoricoApertureDati::getDataApertura));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo loadDati in StoricoApertureController");
			NetLogger.getInstance().addExceptionLogString(LogType.SQL_EXC, e, sql_select);
		}
	}
	
	private void insertTableDati()
	{
		ArrayList<StoricoApertureTRow> al_data = new ArrayList<>();
		
		for (StoricoApertureDati sad : al_dati)
		{
			StoricoApertureTRow sadtr = new StoricoApertureTRow();
			
			sadtr.setLotto(sad.getLotto());
			sadtr.setCollocazione(sad.getCollocazione());
			sadtr.setKgAperti(Double.toString(metodi.approssimaDouble(sad.getKgAperti(), 2)));
			sadtr.setDataApertura(dateFunction.localDateTime2String(sad.getDataApertura(), "dd-MM-yyyy HH:mm:ss"));
			sadtr.setDataFine(dateFunction.localDateTime2String(sad.getDataFine(), "dd-MM-yyyy HH:mm:ss"));
			
			al_data.add(sadtr);
		}
		
		jt_storico.setItems(FXCollections.observableArrayList(al_data));
	}
	
	@FXML
	private void salvaBtnClick(MouseEvent event)
	{
		String s_livello = this.jcbLivello.getSelectionModel().getSelectedItem();
		String s_vincolo = jtf_vincolo.getText();
		int i_livello = 0;
		
		if (s_livello != null && !s_livello.trim().isEmpty())
		{
			s_livello = s_livello.trim();
			
			try
			{
				i_livello = Integer.parseInt(s_livello);
				
				if (i_livello < 0 || i_livello > 3)
				{
					DialogCreator.showAlertDialog("Attenzione",
								"Il LIVELLO \"ZHDC\" deve essere un numero compreso tra 0 e 3",
							"", Alert.AlertType.WARNING);
					
					return;
				}
			}
			catch (NumberFormatException ex)
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il campo  \"ZHDC\" deve essere un numero intero  ",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			if(s_vincolo == null){
				s_vincolo ="";
			}
			
			String sql ="";
			if(isPresente()){
				sql = "UPDATE PRODOTTI_ZDHC "
						+ "SET ts_aggiornamento = NOW() , "
						+ "livello_zdhc  = '" +  i_livello + "', "
						+ "vincolo  = '" + s_vincolo + "', "
						+ "gots = " + ( this.jcheckGOTS.isSelected() ? "true" : "false" ) + " , "
						+ "grs = " +  ( this.jcheckGRS.isSelected() ? "true" : "false" ) + " , "
						+ "utente = '" + utente.getUsername() + "' "
						+ "WHERE codice_prodotto = '" + codiceProdotto + "' "
						+ "AND codice_fornitore = '" + codiceFornitore + "'" ;
			}else{
				sql = "INSERT INTO PRODOTTI_ZDHC "
						+ " (codice_prodotto, codice_fornitore, ts_inserimento, ts_aggiornamento,livello_zdhc,vincolo, gots, grs, utente) "
						+ "VALUES ('" + codiceProdotto + "', '" + codiceFornitore + "',NOW(), NOW(), '" +  i_livello + "','" + s_vincolo + "'," +  (this.jcheckGOTS.isSelected() ? "true" : "false" ) +"," +  (this.jcheckGRS.isSelected() ? "true" : "false" ) + " , '" + utente.getUsername() + "' )" ;
			}
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				con.update(sql);
				con.close();
				Stage stage = (Stage) jb_salva.getScene().getWindow();
				stage.close();
			}
			catch (SQLException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo salvaBtnClick in ADR_SetDatiController");
				netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql);
				DialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore durante l'aggiornamento dei dati dell'prodotti_zdhc",
						"", Alert.AlertType.ERROR);
			}
		}

		

	}
	
	private boolean isPresente()
	{
		String sql_select = "SELECT COUNT(*) " +
				"FROM PRODOTTI_ZDHC  " +
				"WHERE codice_prodotto = '" + codiceProdotto + "' " +
				"AND codice_fornitore = '" + codiceFornitore + "' " ;
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> al_res = con.getResult(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				if (al_res.get(0).get("COUNT(*)") != null)
					return Integer.parseInt(al_res.get(0).get("COUNT(*)")) > 0;
			
			return false;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo isTinto in STAT_RiordiniQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return false;
		}
	}

}