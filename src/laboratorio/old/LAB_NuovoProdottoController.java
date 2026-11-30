package laboratorio.old;

import cucinacolorigestione.CucinaColoriGestione;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import laboratorio.*;
import metodiFX.utils.AutoCompleteCBoxListener;
import metodiFX.utils.DialogCreator;
import network.NetLogger;
import network.beans.LogType;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class LAB_NuovoProdottoController implements Initializable
{
	private final LAB_ListaProdottiSing lp = LAB_ListaProdottiSing.getInstance();
	private final NetLogger netLogger = NetLogger.getInstance();
	private LAB_FornitoreSing fornitoreSing = LAB_FornitoreSing.getInstance(false);
	private LAB_NuovoProdottoSing sing = LAB_NuovoProdottoSing.getInstance(true);
	private boolean isModifica = false;
	private TreeMap<String, String> tm_prod_edit = null;
	
	@FXML
	private TextField jtf_codice;
	@FXML
	private TextField jtf_nome;
	private String jtf_nome_old = "";

	@FXML
	private ComboBox<String> jcb_fornitore;

	private String jcb_fornitore_old;

	@FXML
	private ComboBox<String> jcb_tipo;
	@FXML
	private ComboBox<String> jcb_classe;
	@FXML
	private ComboBox<String> jcb_classe_spec;
	@FXML
	private TextField jtf_nome_comune;
	@FXML
	private TextArea jta_note;

	@FXML
	private ComboBox<String> jcb_stato_fisico;
	
	@FXML
	private Button jb_annulla;
	@FXML
	private Button jb_reset;
	@FXML
	private Button jb_inserisci;

	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		initView();
	}
	
	public void initController(String codice_prodotto, String codice_fornitore, boolean edit)
	{
		isModifica = edit;
		initView();
	
		if (isModifica)
		{
			loadDatiProdottoModifica(codice_prodotto, codice_fornitore);
			jb_inserisci.setText("Salva");
			jb_reset.setDisable(true);
			jcb_tipo.setDisable(true);
		}
	}
	
	private void initView()
	{
		resetCBox(jcb_classe);
		resetCBox(jcb_classe_spec);
		ArrayList<String> al_value_fornitori = new ArrayList<>();
		
		for (LAB_Fornitore f : fornitoreSing.getListaFornitoriLab())
			if (f.isAttivo())
				al_value_fornitori.add(f.getNome());
		
		initCBox(jcb_fornitore, al_value_fornitori);
		initCBox(jcb_stato_fisico, sing.getListaStatiFisici());
		initCBox(jcb_tipo, sing.getListaTipiProd());
		
		jcb_classe.setDisable(true);
		jcb_classe_spec.setDisable(true);
		
		jtf_nome.focusedProperty().addListener((observable, oldValue, newValue) ->
		{
			if (!newValue)
				jtf_nome_comune.setText(jtf_nome.getText());
		});
	}
	
	private void loadDatiProdottoModifica(String codice_prodotto, String codice_fornitore)
	{
		tm_prod_edit = sing.getDatiProdottoModifica(codice_prodotto, codice_fornitore);
		
		if (tm_prod_edit == null)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Il prodotto di cui modificare i dati non è stato trovato",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		jtf_codice.setText(tm_prod_edit.getOrDefault("ap.codice", ""));
		jcb_tipo.getSelectionModel().select(tm_prod_edit.getOrDefault("ap.tipo", ""));
		jcb_classe.getSelectionModel().select(tm_prod_edit.getOrDefault("ap.classe", ""));
		jcb_classe_spec.getSelectionModel().select(tm_prod_edit.getOrDefault("ap.classe_spec", ""));
		jtf_nome.setText(tm_prod_edit.getOrDefault("ap.nome", ""));

		jtf_nome_old = tm_prod_edit.getOrDefault("ap.nome", "");


		LAB_Fornitore fornitore = LAB_FornitoreSing.getInstance(false).getFornitoreByCodiceLab(
				tm_prod_edit.getOrDefault("ap2f.codice_fornitore", ""));
		
		if (fornitore != null) {
			jcb_fornitore.getSelectionModel().select(fornitore.getNome());
			jcb_fornitore_old = fornitore.getNome();
		}
		
		jtf_nome_comune.setText(tm_prod_edit.getOrDefault("ap.nome_comune", ""));
		jta_note.setText(tm_prod_edit.getOrDefault("ap.note", ""));
		jcb_stato_fisico.getSelectionModel().select(tm_prod_edit.getOrDefault("ap.stato_fisico", ""));

	}
	
	private void resetView()
	{
		initView();
		jtf_codice.setText("");
		jtf_nome.setText("");
		jtf_nome_old = "";
		jtf_nome_comune.setText("");
		jta_note.setText("");

	}
	
	private void initCBox(ComboBox<String> jcb, ArrayList<String> al_valori)
	{
		Collections.sort(al_valori);
		
		jcb.getItems().clear();
		jcb.getItems().add("");
		
		Collections.sort(al_valori);
		
		for (String s : al_valori)
			jcb.getItems().add(s);
		
		new AutoCompleteCBoxListener(jcb);
	}
	
	private void resetCBox(ComboBox<String> cbox)
	{
		cbox.getItems().clear();
		cbox.getItems().add("");
		cbox.getSelectionModel().select("");
	}
	
	private void setCBoxClassi(String sel_tipo)
	{
		ArrayList<String> al_classi = sing.getClassiProd(sel_tipo);
		
		if (al_classi.isEmpty())
			return;
		
		Collections.sort(al_classi);
		
		for (String s : al_classi)
			jcb_classe.getItems().add(s);
		
		if (al_classi.size() > 1)
			jcb_classe.setDisable(false);
		else
		{
			jcb_classe.getSelectionModel().select(al_classi.get(0));
			//classeItemSelChanged(null);
		}
	}
	
	private void setCBoxClassiSpec(String sel_tipo, String sel_classe)
	{
		ArrayList<String> al_classi_spec = sing.getClassiSpecProd(sel_tipo, sel_classe);
		
		if (al_classi_spec.isEmpty())
			return;
		
		Collections.sort(al_classi_spec);
		
		for (String s : al_classi_spec)
			jcb_classe_spec.getItems().add(s);
		
		if (al_classi_spec.size() > 1)
			jcb_classe_spec.setDisable(false);
		else
		{
			jcb_classe_spec.getSelectionModel().select(al_classi_spec.get(0));
			//classeSpecItemSelChanged(null);
		}
	}
	
	private void setCodiceProdotto(String tipo, String classe, String classe_spec)
	{
		if (isModifica)
			return;
		
		String codice_prodotto = sing.getNewCodiceProdottoFiltrato(tipo, classe, classe_spec);
		
		if (codice_prodotto == null || codice_prodotto.isEmpty())
			return;
		
		jtf_codice.setText(codice_prodotto);
	}
	
	@FXML
	private void tipoItemSelChanged(ActionEvent ae)
	{
		String sel_item = jcb_tipo.getSelectionModel().getSelectedItem();
		
		//jtf_codice.setText("");
		//resetCBox(jcb_classe);
		//resetCBox(jcb_classe_spec);
		jcb_classe.setDisable(true);
		jcb_classe_spec.setDisable(true);
		
		if (sel_item == null || sel_item.isEmpty())
			return;
		
		setCBoxClassi(sel_item);
	}
	
	@FXML
	private void classeItemSelChanged(ActionEvent ae)
	{
		if (isModifica)
			return;
		
		String sel_tipo = jcb_tipo.getSelectionModel().getSelectedItem();
		String sel_classe = jcb_classe.getSelectionModel().getSelectedItem();
		
		//jtf_codice.setText("");
		//resetCBox(jcb_classe_spec);
		jcb_classe_spec.setDisable(true);
		
		if (sel_classe == null || sel_classe.isEmpty() || sel_tipo == null || sel_tipo.isEmpty())
			return;
		
		setCBoxClassiSpec(sel_tipo, sel_classe);
	}
	
	@FXML
	private void classeSpecItemSelChanged(ActionEvent ae)
	{
		if (isModifica)
			return;
		
		String sel_tipo = jcb_tipo.getSelectionModel().getSelectedItem();
		String sel_classe = jcb_classe.getSelectionModel().getSelectedItem();
		String sel_classe_spec = jcb_classe_spec.getSelectionModel().getSelectedItem();
		
		jtf_codice.setText("");
		
		if (sel_classe == null || sel_classe.isEmpty() ||
				sel_tipo == null || sel_tipo.isEmpty() ||
				sel_classe_spec == null || sel_classe_spec.isEmpty())
			return;
		
		setCodiceProdotto(sel_tipo, sel_classe, sel_classe_spec);
	}
	
	@FXML
	private void annullaBtnClick(MouseEvent event)
	{
		Stage stage = (Stage) jb_annulla.getScene().getWindow();
		
		stage.close();
	}
	
	@FXML
	private void resetBtnClick(MouseEvent event)
	{
		resetView();
		setComponentDisableState(false);
	}
	
	@FXML
	private void inserisciBtnClick(MouseEvent event)
	{

		if (isModifica){
			// MG CHECK SE HO MODIFICATO IL FORNITORE, SE HO TOCCATO QUELLO ALLORA E' UNA INSERT.
			String nuovoFornitore = jcb_fornitore.getSelectionModel().getSelectedItem() == null ? "" :jcb_fornitore.getSelectionModel().getSelectedItem();

			if (!nuovoFornitore.trim().equals(jcb_fornitore_old)){

				Boolean ret = DialogCreator.showConfirmDialog("Attenzione",
						"E' stato cambiato il fornitore dell'articolo, si desidera inserire un nuovo fornitore ?",
						"", "SI, Crea nuovo", "No");
				if (!ret) {
					jcb_fornitore.getSelectionModel().select(jcb_fornitore_old);
					isModifica = true;
				}else {
					isModifica = false;
				}
			}

		}

		String codice = jtf_codice.getText();
		String nome = jtf_nome.getText();
		String fornitore = jcb_fornitore.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_fornitore.getSelectionModel().getSelectedItem();
		String tipo = jcb_tipo.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_tipo.getSelectionModel().getSelectedItem();
		String classe = jcb_classe.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_classe.getSelectionModel().getSelectedItem();
		String classe_spec = jcb_classe_spec.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_classe_spec.getSelectionModel().getSelectedItem();
		String nome_comune = jtf_nome_comune.getText();
		String stato_fisico = jcb_stato_fisico.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_stato_fisico.getSelectionModel().getSelectedItem();
		String nota = jta_note.getText();

		
		if (codice == null || codice.isEmpty() ||
				nome == null || nome.isEmpty() ||
				fornitore.isEmpty() || tipo.isEmpty())
		{
			String error_message = "I campi obbligatori sono:"
					+ "\n\t-Codice"
					+ "\n\t-Nome"
					+ "\n\t-Fornitore"
					+ "\n\t-Tipo";
			
			DialogCreator.showAlertDialog("Attenzione",
					"Alcuni campi obbligatori non sono stati compilati",
					error_message,
					Alert.AlertType.WARNING);
			
			return;
		}
		
		if (nome_comune.isEmpty())
			nome_comune = nome;
		
		codice = getCampoCorretto(codice).toUpperCase();
		nome = getCampoCorretto(nome).toUpperCase();
		fornitore = getCampoCorretto(fornitore);
		tipo = getCampoCorretto(tipo);
		classe = getCampoCorretto(classe);
		classe_spec = getCampoCorretto(classe_spec);
		nome_comune = getCampoCorretto(nome_comune).toUpperCase();
		stato_fisico = getCampoCorretto(stato_fisico);
		nota = getCampoCorretto(nota);

		
		if (!isModifica)
		{
			Boolean b_prod_presente = sing.isProdottoPresente(codice, nome, fornitoreSing.getFornitoreByNome(fornitore).getCodice());
			
			if (b_prod_presente == null)
			{
				DialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore imprevisto",
						"", Alert.AlertType.ERROR);
				
				return;
			}
			
			if (b_prod_presente)
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Esiste già un prodotto con lo stesso codice o lo stesso nome per il fornitore selezionato",
						"", Alert.AlertType.WARNING);
				
				return;
			}
		}
		

		
		TreeMap<String, String> tm_ap2f = new TreeMap<>();
		
		tm_ap2f.put("codice_prodotto", codice);
		tm_ap2f.put("codice_fornitore", fornitoreSing.getFornitoreByNome(fornitore).getCodice());
		
		TreeMap<String, String> tm_ap = new TreeMap<>();
		
		tm_ap.put("codice", codice);
		tm_ap.put("nome", nome);
		tm_ap.put("tipo", tipo);
		tm_ap.put("classe", classe);
		tm_ap.put("classe_spec", classe_spec);
		tm_ap.put("nome_comune", nome_comune);
		tm_ap.put("stato_fisico", stato_fisico);
		tm_ap.put("note", nota);
		tm_ap.put("uso", "true");
		
		
		if (isModifica)
		{
			if (!sing.updateProdotto(tm_ap, tm_ap2f, tm_prod_edit.get("ap2f.codice_fornitore")))
			{
				DialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore imprevisto durante la modifica dei dati del prodotto",
						"", Alert.AlertType.ERROR);
				
				return;
			}
		}
		else
		{
			if (!sing.insertProdotto(tm_ap, tm_ap2f,isModifica))
			{
				DialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore imprevisto durante l'inserimento del nuovo prodotto",
						"", Alert.AlertType.ERROR);
				
				return;
			}
		}



		if (!jtf_nome.getText().equals(jtf_nome_old)){

			// MG TODO MODIFICA NOME DEL FILE
			String s_path_sic = LAB_InfoProdottiController.path_sicurezza + fornitore + "\\" + jtf_nome_old + ".pdf";
			String s_path_sic_new =  LAB_InfoProdottiController.path_sicurezza + fornitore + "\\" + jtf_nome.getText() + ".pdf";

			/*String s_path_tec = LAB_InfoProdottiController.path_tecnica + fornitore + "\\" + jtf_nome_old + ".pdf";
			String s_path_tec_new =  LAB_InfoProdottiController.path_tecnica + fornitore + "\\" + jtf_nome.getText() + ".pdf";
			
			String s_path_ps = LAB_InfoProdottiController.path_primo_soccorso + fornitore + "\\" + jtf_nome_old + ".pdf";
			String s_path_ps_new =  LAB_InfoProdottiController.path_primo_soccorso + fornitore + "\\" + jtf_nome.getText() + ".pdf";*/

			/*this.RinominaFiles(s_path_sic, s_path_sic_new);
			this.RinominaFiles(s_path_tec, s_path_tec_new);
			this.RinominaFiles(s_path_ps, s_path_ps_new);*/

		}


		
		DialogCreator.showAlertDialog("",
				"Prodotto " + (isModifica ? "modificato correttamente" : "inserito correttamente nella lista dei prodotti in uso"),
				"", Alert.AlertType.INFORMATION);
		
		resetView();
		lp.reload();
		fornitoreSing =LAB_FornitoreSing.getInstance(true);
		sing = LAB_NuovoProdottoSing.getInstance(true);
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("LAB_InfoProdotti.fxml"));
			Parent root = loader.load();
			LAB_InfoProdottiController controller = loader.getController();
			
			controller.initView(codice, fornitore, null);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.show();
			
			Stage stage = (Stage)jb_inserisci.getScene().getWindow();
			
			stage.close();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo inserisciBtnClick in NuovoProdottoController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "InfoProdotti.fxml");
		}
	}

	private void RinominaFiles (String s_path_sic, String s_path_sic_new){

		try {
			Path vecchio = Paths.get(s_path_sic);
			Path nuovo = Paths.get(s_path_sic_new);
			if (Files.exists(vecchio) && !Files.exists(nuovo)){
				Files.copy(vecchio, nuovo);
				Files.delete(vecchio);
			}


		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	private String getCampoCorretto(String input)
	{
		if (input == null || input.isEmpty())
			return null;
		
		return input.trim().replaceAll(" +", " ").trim();
	}
	
	private void setComponentDisableState(boolean locked)
	{
		jtf_codice.setDisable(locked);
		jtf_nome.setDisable(locked);
		jcb_tipo.setDisable(locked);
		jcb_classe.setDisable(locked);
		jcb_classe_spec.setDisable(locked);
		jtf_nome_comune.setDisable(locked);
		jcb_stato_fisico.setDisable(locked);
		
		if (locked)
		{
			jtf_codice.setStyle("-fx-opacity: 1.0;");
			jtf_nome.setStyle("-fx-opacity: 1.0;");
			jcb_tipo.setStyle("-fx-opacity: 1.0;");
			jtf_nome_comune.setStyle("-fx-opacity: 1.0;");
			jcb_stato_fisico.setStyle("-fx-opacity: 1.0;");

		}
	}
}