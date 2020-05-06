package cucinacolorigestione;

import arrivi.AutoCompleteComboBoxListener;
import fornitore.beans.Fornitore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import metodiFX.utils.DialogCreator;
import my.metodi.SwitchDB;
import sing.FornitoreSing;
import sing.ListaProdottiSing;
import sing.NuovoProdottoSing;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class NuovoProdottoController implements Initializable
{
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private DialogCreator dialogCreator = DialogCreator.getInstance();
	private FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private NuovoProdottoSing sing = NuovoProdottoSing.getInstance();
	private ListaProdottiSing lp = ListaProdottiSing.getInstance();
	
	@FXML
	private TextField jtf_codice;
	@FXML
	private TextField jtf_nome;
	@FXML
	private ComboBox<String> jcb_fornitore;
	@FXML
	private ComboBox<String> jcb_tipo;
	@FXML
	private ComboBox<String> jcb_classe;
	@FXML
	private ComboBox<String> jcb_classe_spec;
	@FXML
	private TextField jtf_nome_comune;
	@FXML
	private TextField jtf_nome_dpa90;
	@FXML
	private TextField jtf_color_index;
	@FXML
	private TextField jtf_nome_color_index;
	@FXML
	private ComboBox<String> jcb_classe_chimica;
	@FXML
	private ComboBox<String> jcb_stato_fisico;
	@FXML
	private TextField jtf_utilizzo;
	@FXML
	private TextField jtf_funzione;
	@FXML
	private ComboBox<String> jcb_processo_utilizzo;
	@FXML
	private ComboBox<String> jcb_funzione_icea;
	@FXML
	private TextArea jta_note;
	@FXML
	private Button jb_annulla;
	@FXML
	private Button jb_reset;
	@FXML
	private Button jb_inserisci;
	@FXML
	private Button jb_copia;
	
	@Override
	public void initialize(URL url, ResourceBundle rb)
	{
		initView();
	}
	
	private void initView()
	{
		initCBox(jcb_classe, sing.getListaClassi());
		initCBox(jcb_classe_chimica, sing.getListaClassiChimiche());
		initCBox(jcb_classe_spec, sing.getListaClassiSpec());
		
		ArrayList<String> al_value_fornitori = new ArrayList<>();
		
		for (Fornitore f : fornitoreSing.getListaFornitori())
			if (f.isAttivo())
				al_value_fornitori.add(f.getNome());
		
		initCBox(jcb_fornitore, al_value_fornitori);
		initCBox(jcb_funzione_icea, sing.getListaFunzioniICEA());
		initCBox(jcb_processo_utilizzo, sing.getListaProcessiUtilizzo());
		initCBox(jcb_stato_fisico, sing.getListaStatiFisici());
		initCBox(jcb_tipo, sing.getListaTipi());
		
		jcb_classe.setDisable(true);
		jcb_classe_spec.setDisable(true);
		
		jtf_nome.focusedProperty().addListener((observable, oldValue, newValue) ->
		{
			if (!newValue)
			{
				jtf_nome_comune.setText(jtf_nome.getText());
				jtf_nome_dpa90.setText(jtf_nome.getText());
			}
		});
	}
	
	private void resetView()
	{
		initView();
		jtf_codice.setText("");
		jtf_nome.setText("");
		jtf_nome_comune.setText("");
		jtf_nome_dpa90.setText("");
		jtf_color_index.setText("");
		jtf_nome_color_index.setText("");
		jtf_utilizzo.setText("");
		jtf_funzione.setText("");
		jta_note.setText("");
	}
	
	private void initCBox(ComboBox<String> jcb, ArrayList<String> al_valori)
	{
		jcb.getItems().clear();
		jcb.getItems().add("");
		
		Collections.sort(al_valori);
		
		for (String s : al_valori)
			jcb.getItems().add(s);
		
		new AutoCompleteComboBoxListener<>(jcb);
	}
	
	@FXML
	private void itemSelChanged(ActionEvent ae)
	{
		String sel_item = jcb_tipo.getSelectionModel().getSelectedItem();
		
		if (sel_item == null || sel_item.isEmpty())
		{
			jcb_classe.getSelectionModel().select("");
			jcb_classe_spec.getSelectionModel().select("");
			jcb_classe.setDisable(true);
			jcb_classe_spec.setDisable(true);
			
			return;
		}
		
		if (sel_item.equals("generale") || sel_item.equals("manutenzione"))
		{
			jcb_classe.getSelectionModel().select(sel_item);
			jcb_classe.setDisable(true);
			jcb_classe_spec.setDisable(true);
		}
		else
		{
			jcb_classe.getSelectionModel().select("");
			jcb_classe_spec.getSelectionModel().select("");
			jcb_classe.setDisable(false);
			jcb_classe_spec.setDisable(false);
		}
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
		String nome_dpa90 = jtf_nome_dpa90.getText();
		String color_index = jtf_color_index.getText();
		String nome_color_index = jtf_nome_color_index.getText();
		String classe_chimica = jcb_classe_chimica.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_classe_chimica.getSelectionModel().getSelectedItem();
		String stato_fisico = jcb_stato_fisico.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_stato_fisico.getSelectionModel().getSelectedItem();
		String utilizzo = jtf_utilizzo.getText();
		String funzione = jtf_funzione.getText();
		String processo_utilizzo = jcb_processo_utilizzo.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_processo_utilizzo.getSelectionModel().getSelectedItem();
		String funzione_icea = jcb_funzione_icea.getSelectionModel().getSelectedItem() == null ? "" :
				jcb_funzione_icea.getSelectionModel().getSelectedItem();
		String note = jta_note.getText();
		
		if (codice == null || codice.isEmpty() ||
				nome == null || nome.isEmpty() ||
				fornitore.isEmpty() || tipo.isEmpty() ||
				classe.isEmpty() || stato_fisico.isEmpty() ||
				classe_spec.isEmpty())
		{
			String error_message = "I campi obbligatori sono:"
					+ "\n\t-Codice"
					+ "\n\t-Nome"
					+ "\n\t-Fornitore"
					+ "\n\t-Tipo"
					+ "\n\t-Classe"
					+ "\n\t-Classe specifica"
					+ "\n\t-Stato fisico";
			
			dialogCreator.showAlertDialog("Attenzione",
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
		nome_dpa90 = getCampoCorretto(nome_dpa90) == null ? null : getCampoCorretto(nome_dpa90).toUpperCase();
		color_index = getCampoCorretto(color_index);
		nome_color_index = getCampoCorretto(nome_color_index);
		classe_chimica = getCampoCorretto(classe_chimica);
		stato_fisico = getCampoCorretto(stato_fisico);
		utilizzo = getCampoCorretto(utilizzo);
		funzione = getCampoCorretto(funzione);
		processo_utilizzo = getCampoCorretto(processo_utilizzo);
		funzione_icea = getCampoCorretto(funzione_icea);
		note = getCampoCorretto(note);
		
		Boolean b_prod_presente = sing.isProdottoPresente(codice, nome, fornitoreSing.getFornitoreByNome(fornitore).getCodice());
		
		if (b_prod_presente == null)
		{
			dialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore imprevisto",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		if (b_prod_presente)
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Esiste già un prodotto con lo stesso codice o lo stesso nome per il fornitore selezionato",
					"", Alert.AlertType.WARNING);
			
			return;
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
		tm_ap.put("nome_dpa90", nome_dpa90);
		tm_ap.put("color_index", color_index);
		tm_ap.put("nome_color_index", nome_color_index);
		tm_ap.put("class_chimica", classe_chimica);
		tm_ap.put("stato_fisico", stato_fisico);
		tm_ap.put("utilizzo", utilizzo);
		tm_ap.put("funzione", funzione);
		tm_ap.put("processo_utilizzo", processo_utilizzo);
		tm_ap.put("funzione_icea", funzione_icea);
		tm_ap.put("note", note);
		
		if (!sing.insertProdotto(tm_ap, tm_ap2f))
		{
			dialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore imprevisto durante l'inserimento del nuovo prodotto",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		dialogCreator.showAlertDialog("",
				"Prodotto inserito correttamente nella lista dei prodotti in uso",
				"", Alert.AlertType.INFORMATION);
		
		resetView();
		lp.reload();
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("InfoProdotti.fxml"));
			Parent root = loader.load();
			InfoProdottiController controller = loader.getController();
			
			controller.initView(codice, fornitore, null);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.show();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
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
		jtf_nome_dpa90.setDisable(locked);
		jtf_color_index.setDisable(locked);
		jtf_nome_color_index.setDisable(locked);
		jcb_classe_chimica.setDisable(locked);
		jcb_stato_fisico.setDisable(locked);
		jtf_utilizzo.setDisable(locked);
		jtf_funzione.setDisable(locked);
		jcb_processo_utilizzo.setDisable(locked);
		jcb_funzione_icea.setDisable(locked);
		jta_note.setDisable(locked);
		
		if (locked)
		{
			jtf_codice.setStyle("-fx-opacity: 1.0;");
			jtf_nome.setStyle("-fx-opacity: 1.0;");
			jcb_tipo.setStyle("-fx-opacity: 1.0;");
			jcb_classe.setStyle("-fx-opacity: 1.0;");
			jcb_classe_spec.setStyle("-fx-opacity: 1.0;");
			jtf_nome_comune.setStyle("-fx-opacity: 1.0;");
			jtf_nome_dpa90.setStyle("-fx-opacity: 1.0;");
			jtf_color_index.setStyle("-fx-opacity: 1.0;");
			jtf_nome_color_index.setStyle("-fx-opacity: 1.0;");
			jcb_classe_chimica.setStyle("-fx-opacity: 1.0;");
			jcb_stato_fisico.setStyle("-fx-opacity: 1.0;");
			jtf_utilizzo.setStyle("-fx-opacity: 1.0;");
			jtf_funzione.setStyle("-fx-opacity: 1.0;");
			jcb_processo_utilizzo.setStyle("-fx-opacity: 1.0;");
			jcb_funzione_icea.setStyle("-fx-opacity: 1.0;");
			jta_note.setStyle("-fx-opacity: 1.0;");
		}
	}
	
	@FXML
	private void copiaProdottoBtnClick(MouseEvent event)
	{
		TreeMap<String, String> tm_prod_copia = null;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("InfoProdotti.fxml"));
			Parent root = loader.load();
			InfoProdottiController controller = loader.getController();
			
			controller.initView(null, null, 0);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			tm_prod_copia = controller.getProdottoCopia();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
		}
		
		if (tm_prod_copia != null)
			loadDatiProdCopia(tm_prod_copia);
	}
	
	private void loadDatiProdCopia(TreeMap<String, String> tm_copia)
	{
		setComponentDisableState(true);
		
		jtf_codice.setText(tm_copia.get("codice"));
		jtf_nome.setText(tm_copia.get("nome"));
		jcb_tipo.getSelectionModel().select(tm_copia.getOrDefault("tipo", ""));
		jcb_classe.getSelectionModel().select(tm_copia.getOrDefault("classe", ""));
		jcb_classe_spec.getSelectionModel().select(tm_copia.getOrDefault("classe_spec", ""));
		jtf_nome_comune.setText(tm_copia.get("nome_comune"));
		jtf_nome_dpa90.setText(tm_copia.getOrDefault("nome_dpa90", ""));
		jtf_color_index.setText(tm_copia.getOrDefault("color_index", ""));
		jtf_nome_color_index.setText(tm_copia.getOrDefault("nome_color_index", ""));
		jcb_classe_chimica.getSelectionModel().select(tm_copia.getOrDefault("class_chimica", ""));
		jcb_stato_fisico.getSelectionModel().select(tm_copia.getOrDefault("stato_fisico", ""));
		jtf_utilizzo.setText(tm_copia.getOrDefault("utilizzo", ""));
		jtf_funzione.setText(tm_copia.getOrDefault("funzione", ""));
		jcb_processo_utilizzo.getSelectionModel().select(tm_copia.getOrDefault("processo_utilizzo", ""));
		jcb_funzione_icea.getSelectionModel().select(tm_copia.getOrDefault("funzione_icea", ""));
		jta_note.setText(tm_copia.getOrDefault("note", ""));
	}
}