package reso_prodotti;

import cucinacolorigestione.CucinaColoriGestione;
import device.utils.CustomLogger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import reso_prodotti.beans.ResoProdottoLotti;
import scarico_prodotti.ScaricoProdottoController;
import sing.FornitoreSing;
import sing.ListaProdottiSing;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class ResoProdottoInserisciController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final Metodi metodi = new Metodi();
	private TreeMap<String, String> tm_prod = new TreeMap<>();
	private ArrayList<ResoProdottoLotti> al_prod_mag = new ArrayList<>();
	
	@FXML
	private Button jb_prodotto_sel;
	@FXML
	private Label jl_prodotto;
	@FXML
	private Label jl_fornitore;
	@FXML
	private AnchorPane paneDatiReso;
	@FXML
	private ComboBox<String> jcb_lotto;
	@FXML
	private ComboBox<String> jcb_num_scatole;
	@FXML
	private Label jl_kg_scatola;
	@FXML
	private TextField jtf_num_bolla;
	@FXML
	private DatePicker jdc_data_bolla;
	@FXML
	private TextArea jta_motivazione;
	@FXML
	private Button jb_inserisci;
	@FXML
	private Button jb_annulla;
	@FXML
	private Label jl_peso_tot;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	private void resetView()
	{
		jl_prodotto.setText("Prodotto:");
		jl_fornitore.setText("Fornitore:");
		paneDatiReso.setDisable(true);
		jcb_lotto.getItems().clear();
		jcb_num_scatole.getItems().clear();
		jcb_num_scatole.setDisable(true);
		jl_kg_scatola.setText("Peso per scatola:");
		jtf_num_bolla.setText("");
		jdc_data_bolla.setValue(null);
		jta_motivazione.setText("");
	}
	
	private void setProdottoView()
	{
		paneDatiReso.setDisable(false);
		getDatiMagazzino(tm_prod.get("lotto"));
		
		jcb_lotto.getItems().clear();
		
		if (al_prod_mag.isEmpty())
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Il prodotto selezionato non ha lotti in giacenza in magazzino.\n" +
							"Non è quindi possibile effettuare il reso del prodotto selezionato",
					"", Alert.AlertType.WARNING);
			
			resetView();
			tm_prod = null;
			al_prod_mag = new ArrayList<>();
		}
		
		ArrayList<String> al_lotti = new ArrayList<>();
		
		for (ResoProdottoLotti rpl : al_prod_mag)
			al_lotti.add(rpl.getLotto());
		
		if (al_lotti.size() == 1)
		{
			jcb_lotto.getItems().add(al_lotti.get(0));
			jcb_lotto.getSelectionModel().select(al_lotti.get(0));
			jcbLottoValueChange(null);
		}
		else
		{
			jcb_lotto.getItems().add("");
			
			for (String s : al_lotti)
				jcb_lotto.getItems().add(s);
		}
	}
	
	private void getDatiMagazzino(String lotto)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT lotto, numero_lotti, peso_lotto "
					+ "FROM prodotti_magazzino "
					+ "WHERE codice_prodotto = '" + tm_prod.get("codice_prodotto").split(" - ")[0].trim() + "' "
					+ "AND codice_fornitore = '" + tm_prod.get("codice_fornitore") + "' "
					+ "AND lotto = '" + lotto + "'";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
				{
					ResoProdottoLotti rpl = new ResoProdottoLotti();
					
					rpl.setLotto(tm_res.get("lotto"));
					rpl.setNumeroLotti(Integer.parseInt(tm_res.get("numero_lotti")));
					rpl.setPesoLotto(metodi.approssimaDouble(Double.parseDouble(tm_res.get("peso_lotto").replace(",", ".")), 2));
					
					al_prod_mag.add(rpl);
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getDatiMagazzino in ResoProdottoInserisciController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	@FXML
	private void selProdottoBtnClick(MouseEvent event)
	{
		resetView();
		tm_prod = null;
		al_prod_mag = new ArrayList<>();
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ScaricoProdotto.fxml"));
			Parent root = loader.load();
			ScaricoProdottoController controller = loader.getController();
			
			controller.setForReso(true);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			tm_prod = controller.getDatiReso();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo selProdottoBtnClick in ResoProdottoInserisciController");
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
		
		if (tm_prod != null)
		{
			jl_prodotto.setText("Prodotto: " + tm_prod.get("codice_prodotto") + " - " +
					ListaProdottiSing.getInstance().getProdottoByCodici(tm_prod.get("codice_prodotto"), tm_prod.get("codice_fornitore")).getNome());
			jl_fornitore.setText("Fornitore: " + fornitoreSing.getFornitoreByCodice(tm_prod.get("codice_fornitore")).getNome());
			setProdottoView();
		}
	}
	
	@FXML
	private void jcbLottoValueChange(ActionEvent event)
	{
		String sel_lotto = jcb_lotto.getSelectionModel().getSelectedItem();
		
		jcb_num_scatole.getItems().clear();
		jl_kg_scatola.setText("Peso per scatola: ");
		
		if (sel_lotto == null || sel_lotto.isEmpty())
			return;
		
		ResoProdottoLotti rpl = getProdottoMagByLotto(sel_lotto);
		
		if (rpl == null)
			return;
		
		jl_kg_scatola.setText("Peso per scatola: " + rpl.getPesoLotto() + " Kg");
		jcb_num_scatole.setDisable(false);
		
		if (rpl.getNumeroLotti() == 1)
		{
			jcb_num_scatole.getItems().add("1");
			scatoleValueChange(event);
		}
		else
		{
			jcb_num_scatole.getItems().add("");
			
			for (int i = 0; i < rpl.getNumeroLotti(); i++)
				jcb_num_scatole.getItems().add(Integer.toString(i + 1));
		}
	}
	
	private ResoProdottoLotti getProdottoMagByLotto(String lotto)
	{
		for (ResoProdottoLotti rpl : al_prod_mag)
			if (rpl.getLotto().equals(lotto))
				return rpl;
		
		return null;
	}
	
	@FXML
	private void scatoleValueChange(ActionEvent event)
	{
		String sel_num_scatole = jcb_num_scatole.getSelectionModel().getSelectedItem();
		
		jl_peso_tot.setText("Peso totale:");
		
		if (sel_num_scatole == null || sel_num_scatole.isEmpty())
			return;
		
		int sel_scatole = Integer.parseInt(sel_num_scatole);
		double peso_scatola = metodi.approssimaDouble(Double.parseDouble(jl_kg_scatola.getText().replace("Peso per scatola: ", "")
				.replace(" Kg", "").replace(",", ".").trim().replace(",", ".")), 2);
		
		jl_peso_tot.setText("Peso totale: " + metodi.approssimaDouble(((double)sel_scatole) * peso_scatola, 2) + " Kg");
	}
	
	@FXML
	private void inserisciBtnClick(MouseEvent event)
	{
		if (tm_prod == null || tm_prod.isEmpty())
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Nessun prodotto selezionato",
					"Selezionare un prodotto per poterne effettuare il reso",
					Alert.AlertType.WARNING);
			
			return;
		}
		
		String lotto = jcb_lotto.getSelectionModel().getSelectedItem();
		String num_scatole = jcb_num_scatole.getSelectionModel().getSelectedItem();
		String s_peso_tot = jl_peso_tot.getText().replace("Peso totale: ", "")
				.replace(" Kg", "").replace(",", ".").trim();
		String s_peso_lotto = jl_kg_scatola.getText().replace("Peso per scatola: ", "")
				.replace(" Kg", "").replace(",", ".").trim();
		String num_bolla_reso = jtf_num_bolla.getText().trim();
		LocalDate data_bolla_reso = jdc_data_bolla.getValue();
		String motivazione = jta_motivazione.getText().trim();
		
		if (lotto == null || lotto.isEmpty() ||
				num_scatole == null || num_scatole.isEmpty() ||
				s_peso_tot.isEmpty() || num_bolla_reso.isEmpty() ||
				motivazione.isEmpty() || data_bolla_reso == null)
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Compilare tutti i campi obbligatori per inserire il reso",
					"",
					Alert.AlertType.WARNING);
			
			return;
		}
		
		TreeMap<String, String> tm_insert = new TreeMap<>();
		
		tm_insert.put("codice_prodotto", tm_prod.get("codice_prodotto").split(" - ")[0].trim());
		tm_insert.put("peso", Double.toString(metodi.approssimaDouble(Double.parseDouble(s_peso_tot), 2)));
		tm_insert.put("data_bolla", dateFunction.localDate2String(data_bolla_reso, "yyyy-MM-dd"));
		tm_insert.put("motivazione", motivazione);
		tm_insert.put("lotto", lotto);
		tm_insert.put("codice_fornitore", tm_prod.get("codice_fornitore"));
		tm_insert.put("bolla_numero", num_bolla_reso);
		
		boolean updateMag = updateProdottiMagazzino(lotto,
				metodi.approssimaDouble(Double.parseDouble(s_peso_lotto.replace(",", ".")), 2),
				Integer.parseInt(num_scatole));
		boolean insertReso = inserisciReso(tm_insert);
		
		if (updateMag && insertReso)
		{
			Stage stage = (Stage) jb_inserisci.getScene().getWindow();
			
			stage.close();
		}
		else
		{
			String testo = "Si è verificato un errore durante:";
			
			if (!insertReso)
				testo += "\n-Inserimento del reso del prodotto";
			
			if (!updateMag)
				testo += "\n-Aggiornamento della giacenza del prodotto in magazzino";
			
			dialogCreator.showAlertDialog("Errore",
					testo, "", Alert.AlertType.ERROR);
		}
	}
	
	private boolean updateProdottiMagazzino(String lotto, double peso_lotto, int num_scatole)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql = "";
			
			if (hasToDelete(lotto, peso_lotto, num_scatole))
				sql = "DELETE FROM prodotti_magazzino ";
			else
				sql = "UPDATE prodotti_magazzino "
						+ "SET numero_lotti = numero_lotti - " + num_scatole + " ";
			
			sql += "WHERE codice_prodotto = '" + tm_prod.get("codice_prodotto").split(" - ")[0].trim() + "' "
					+ "AND codice_fornitore = '" + tm_prod.get("codice_fornitore") + "' "
					+ "AND lotto = '" + lotto + "' "
					+ "AND peso_lotto = " + metodi.approssimaDouble(peso_lotto, 2) + " "
					+ "AND numero_lotti = " + num_scatole;
			
			con.update(sql);
			con.close();
			
			return true;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo updateProdottiMagazzino in ResoProdottoInserisciController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			
			return false;
		}
	}
	
	private boolean inserisciReso(TreeMap<String, String> tm_reso)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
			
			al_row.add(tm_reso);
			
			con.insertAl(al_row, "prodotti_out");
			con.close();
			
			return true;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo inserisciReso in ResoProdottoInserisciController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			
			return false;
		}
	}
	
	private boolean hasToDelete(String lotto, double peso_lotto, int num_scatole)
	{
		ResoProdottoLotti rpl = getProdottoMagByLotto(lotto);
		
		return rpl.getNumeroLotti() == num_scatole && rpl.getPesoLotto() == metodi.approssimaDouble(peso_lotto, 2);
	}
	
	@FXML
	private void annullaBtnClick(MouseEvent event)
	{
		Stage stage = (Stage) jb_annulla.getScene().getWindow();
		
		stage.close();
	}
}