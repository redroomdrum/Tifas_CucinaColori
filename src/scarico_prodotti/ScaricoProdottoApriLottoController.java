package scarico_prodotti;

import device.utils.CustomLogger;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sing.FornitoreSing;

import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class ScaricoProdottoApriLottoController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final Metodi metodi = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String s_collocazione = "";
	private String s_tipo = "";
	private String s_info = "";
	private String s_nome = "";
	private String s_nome_fornitore = "";
	
	@FXML
	private Label jl_colorante;
	@FXML
	private Label jl_info;
	@FXML
	private Button jb_ok;
	@FXML
	private ComboBox<String> jcb_collocazione;
	@FXML
	private ComboBox<String> jcb_scatole;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String info, String nome, String tipo, String nm)
	{
		s_info = info;
		s_nome = nome;
		s_tipo = tipo;
		s_nome_fornitore = nm;
		
		setView();
	}
	
	private void setView()
	{
		jl_colorante.setText(s_nome);
		jl_info.setText(s_info);
		
		jcb_collocazione.getItems().clear();
		
		setCollocazione();
		setNumeroScatole();
	}
	
	private void setCollocazione()
	{
		String s = s_info.split("->")[1];
		String peso = s.split("x")[0].replace("Kg", "").trim();
		double i_peso = Double.parseDouble(peso);
		
		if (s_tipo.equals("colorante auto"))
			jcb_collocazione.getItems().add("Silos");
		else if (s_tipo.equals("colorante manuale"))
			jcb_collocazione.getItems().add("Manuale");
		else
		{
			if (i_peso <= 250)
				jcb_collocazione.getItems().add("Manuale");
			else
			{
				jcb_collocazione.getItems().add("");
				jcb_collocazione.getItems().add("Manuale");
				jcb_collocazione.getItems().add("Cisterna");
			}
		}
		
		if (jcb_collocazione.getItems().size() == 1)
			jcb_collocazione.getSelectionModel().select(0);
	}
	
	private void setNumeroScatole()
	{
		String s = s_info.split("->")[1];
		String numero = s.split("x")[1].replace("pz", "").trim();
		int i_numero = Integer.parseInt(numero);
		
		jcb_scatole.getItems().clear();
		
		for (int i = 0; i < i_numero; i++)
			jcb_scatole.getItems().add(Integer.toString(i + 1));
		
		if (jcb_scatole.getItems().size() == 1)
			jcb_scatole.getSelectionModel().select(0);
	}
	
	private int getNumeroScatoleDB()
	{
		try
		{
			String s_lotto = s_info.split("->")[0].trim();
			String s_prod = s_nome.split("-")[0].trim();
			String s_fornitore = FornitoreSing.getInstance(false).getFornitoreByNome(s_nome_fornitore).getCodice();
			String s_peso_lotto = s_info.split("->")[1];
			
			s_peso_lotto = metodi.approssima(Double.parseDouble(s_peso_lotto.split("Kg")[0].trim()), 2);
			
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT numero_lotti " +
					"FROM prodotti_magazzino " +
					"WHERE codice_prodotto = '" + s_prod + "' " +
					"AND codice_fornitore = '" + s_fornitore + "' " +
					"AND lotto = '" + s_lotto + "' " +
					"AND peso_lotto = " + s_peso_lotto;
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res == null || al_res.isEmpty())
				return -1;
			
			return Integer.parseInt(al_res.get(0).get("numero_lotti"));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getNumeroScatoleDB in ScaricoProdottoApriLottoController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return -1;
		}
	}
	
	@FXML
	private void jbOKMouseClick(MouseEvent event)
	{
		try
		{
			s_collocazione = jcb_collocazione.getSelectionModel().getSelectedItem();
			
			if (s_collocazione == null || s_collocazione.isEmpty())
			{
				dialogCreator.showAlertDialog("Attenzione",
						"Collocazione del prodotto mancance",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			String s_lotto = s_info.split("->")[0].trim();
			String s_peso_lotto = s_info.split("->")[1];
			
			s_peso_lotto = metodi.approssima(Double.parseDouble(s_peso_lotto.split("Kg")[0].trim()), 2);
			
			int i_scatole = Integer.parseInt(jcb_scatole.getSelectionModel().getSelectedItem());
			int scatole_db = getNumeroScatoleDB();
			
			if (i_scatole > scatole_db)
			{
				dialogCreator.showAlertDialog("Attenzione",
						"Il numero di scatole inserito supera il numero di scatole in magazzino.\n" +
								"Numero scatole in magazzino: " + scatole_db,
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			Calendar now = Calendar.getInstance();
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			
			for (int i = 0; i < i_scatole; i++)
			{
				setDataFineLotto(s_nome.split("-")[0].trim(), s_collocazione, i == 0);
				
				now.add(Calendar.SECOND, 1);
				
				String s_sql = "INSERT INTO prodotti_uso_cc (id_prodotto, lotto, "
						+ "peso_lotto, collocazione, utente, codice_fornitore) "
						+ "VALUES ("
						+ "'" + s_nome.split("-")[0].trim() + "',"
						+ "'" + s_lotto + "',"
						+ s_peso_lotto
						+ ",'" + s_collocazione + "',"
						+ "'" + UserSing.getInstance(false, "TrackerView").getUtenteLoggato().getUsername() + "'"
						+ ",'" + FornitoreSing.getInstance(false).getFornitoreByNome(s_nome_fornitore).getCodice() + "')";
				
				conPG.update(s_sql);
				CustomLogger.getInstance("CucinaColoriGestione").addLogString(s_sql);
			}
			
			conPG.close();
			
			dialogCreator.showAlertDialog("",
					"Apertura del prodotto effettuata correttamente",
					"", Alert.AlertType.INFORMATION);
			
			Stage stage = (Stage) jl_colorante.getScene().getWindow();
			
			stage.close();
		}
		catch (SQLException ex)
		{
			CustomLogger.getInstance("CucinaColoriGestione").addLogString(
					"Errore apertura scatole prodotto: " + s_nome.split("-")[0].trim() + " lotto: " + s_info.split("->")[0].trim() + " " + ex.getMessage());
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			ex.printStackTrace();
		}
	}
	
	private void setDataFineLotto(String codice_prodotto, String collocazione, boolean first)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql = "UPDATE prodotti_uso_cc pcc3 ";
			
			if (first)
				sql += "SET data_fine = now() ";
			else
				sql += "SET data_fine = data_inserimento + INTERVAL '999 milliseconds' ";
			
			sql += "WHERE "
					+ " data_fine is NULL "
					+ " AND (pcc3.id_prodotto, pcc3.lotto, pcc3.data_inserimento, pcc3.collocazione) = ("
					+ "SELECT pcc1.id_prodotto, pcc1.lotto, pcc1.data_inserimento, pcc1.collocazione "
					+ "FROM prodotti_uso_cc pcc1 "
					+ "WHERE pcc1.id_prodotto = '" + codice_prodotto + "' "
					+ "AND pcc1.collocazione = '" + collocazione + "' "
					+ "AND pcc1.data_inserimento = ("
					+ "SELECT MAX(pcc2.data_inserimento) "
					+ "FROM prodotti_uso_cc pcc2 "
					+ "WHERE pcc2.id_prodotto = '" + codice_prodotto + "' "
					+ "AND pcc2.collocazione = '" + collocazione + "' "
					+ ")"
					+ ")";
			CustomLogger.getInstance("CucinaColoriGestione").addLogString(sql);
			
			con.update(sql);
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
}
