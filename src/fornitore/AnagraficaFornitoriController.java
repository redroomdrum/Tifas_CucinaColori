package fornitore;

import fornitore.beans.Fornitore;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import jfx_table_row.FornitoreTRow;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import sing.FornitoreSing;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

public class AnagraficaFornitoriController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	
	@FXML
	private TableView<FornitoreTRow> jt_ricerca;
	@FXML
	private TableColumn<FornitoreTRow, String> colCodice;
	@FXML
	private TableColumn<FornitoreTRow, String> colNome;
	@FXML
	private TextField jtf_ricerca;
	@FXML
	private AnchorPane paneAnagrafica;
	@FXML
	private Button jb_salva;
	@FXML
	private Button jb_elimina;
	@FXML
	private Button jb_nuovo;
	@FXML
	private TextField jtf_codice;
	@FXML
	private TextField jtf_nome;
	@FXML
	private TextField jtf_telefono;
	@FXML
	private TextArea jta_mail;
	@FXML
	private TextArea jta_msds_mail;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		initTableRicerca();
		fillListaFornitori(fornitoreSing.getListaFornitori());
		restoreAnagraficaState();
		setPermessi();
	}
	
	private void setPermessi()
	{
		UserSing userSing = UserSing.getInstance(false, "");
		
		switch (userSing.getUtenteLoggato().getIdGruppo())
		{
			case 0:
			case 2:
			case 9:
				jb_salva.setDisable(true);
				jb_elimina.setDisable(true);
				jb_nuovo.setDisable(true);
				jtf_codice.setEditable(false);
				jtf_nome.setEditable(false);
				jta_mail.setEditable(false);
				jta_msds_mail.setEditable(false);
				jtf_telefono.setEditable(false);
				jta_mail.setText("");
				jta_msds_mail.setText("");
				jtf_telefono.setText("");
				break;
			case 1:
			case 3:
			case 5:
			case 6:
			case 8:
				jb_salva.setDisable(true);
				jb_elimina.setDisable(true);
				jb_nuovo.setDisable(true);
				jtf_codice.setEditable(false);
				jtf_nome.setEditable(false);
				jta_mail.setEditable(false);
				jta_msds_mail.setEditable(false);
				jtf_telefono.setEditable(false);
				break;
			default:
				break;
		}
	}
	
	private void initTableRicerca()
	{
		jt_ricerca.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_ricerca.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
	}
	
	private void fillListaFornitori(ArrayList<Fornitore> al_fornitori)
	{
		al_fornitori.sort(Comparator.comparing(Fornitore::getNome));
		
		ArrayList<FornitoreTRow> al_row = new ArrayList<>();
		
		for (Fornitore fornitore : al_fornitori)
			if (fornitore.isAttivo())
			{
				FornitoreTRow ftr = new FornitoreTRow();
				
				ftr.setCodice(fornitore.getCodice());
				ftr.setNome(fornitore.getNome());
				
				al_row.add(ftr);
			}
		
		jt_ricerca.setItems(FXCollections.observableList(al_row));
	}
	
	@FXML
	private void fornitoreRicercaMouseClick(MouseEvent me)
	{
		FornitoreTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
		{
			restoreAnagraficaState();
			
			return;
		}
		
		Fornitore fornitore = fornitoreSing.getFornitoreByCodice(sel_row.getCodice());
		
		if (fornitore == null)
		{
			dialogCreator.showAlertDialog("Attenzione",
					"I dati del fornitore selezionato non sono stati trovati",
					"", Alert.AlertType.WARNING);
			restoreAnagraficaState();
			
			return;
		}
		
		ArrayList<String> al_mail = new ArrayList<>();
		ArrayList<String> al_msds_mail = new ArrayList<>();
		
		if (fornitore.getEmail() != null && !fornitore.getEmail().isEmpty())
			for (String s : fornitore.getEmail().split(","))
				al_mail.add(s.trim());
		
		if (fornitore.getEmailMSDS() != null && !fornitore.getEmailMSDS().isEmpty())
			for (String s : fornitore.getEmailMSDS().split(","))
				al_msds_mail.add(s.trim());
		
		jtf_codice.setText(fornitore.getCodice());
		jtf_nome.setText(fornitore.getNome());
		jta_mail.setText(String.join("\n", al_mail));
		jta_msds_mail.setText(String.join("\n", al_msds_mail));
		
		if (fornitore.getTelefono() != null && !fornitore.getTelefono().isEmpty())
			jtf_telefono.setText(fornitore.getTelefono());
		
		jtf_codice.setDisable(true);
		jtf_nome.setDisable(false);
		jtf_nome.setEditable(true);
		jtf_telefono.setDisable(false);
		jtf_telefono.setEditable(true);
		jta_mail.setDisable(false);
		jta_mail.setEditable(true);
		jta_msds_mail.setDisable(false);
		jta_msds_mail.setEditable(true);
		jb_elimina.setDisable(false);
		jb_salva.setDisable(false);
		jb_nuovo.setDisable(false);
		
		setPermessi();
	}
	
	@FXML
	private void salvaBtnClick(MouseEvent me)
	{
		String codice = jtf_codice.getText().trim();
		String nome = jtf_nome.getText().trim();
		String mail = jta_mail.getText().trim().replace(" ", "").replace("\n", ",");
		String msds_mail = jta_msds_mail.getText().trim().replace(" ", "").replace("\n", ",");
		String telefono = jtf_telefono.getText().trim();
		
		if (!checkDatiSave(codice, nome, mail, msds_mail))
			return;
		
		Fornitore fornitoreSave = new Fornitore();
		Fornitore fornitore = fornitoreSing.getFornitoreByCodice(codice);
		
		fornitoreSave.setCodice(codice);
		fornitoreSave.setNome(nome.toUpperCase());
		fornitoreSave.setEmail(mail.toLowerCase());
		
		if (!msds_mail.isEmpty())
			fornitoreSave.setEmailMSDS(msds_mail.toLowerCase());
		else
			fornitoreSave.setEmailMSDS(null);
		
		if (!telefono.isEmpty())
			fornitoreSave.setTelefono(telefono);
		else
			fornitoreSave.setTelefono(null);
		
		if (fornitore == null)
		{
			if (fornitoreSing.isFornitorePresente(codice))
			{
				dialogCreator.showAlertDialog("Attenzione",
						"Esiste già un fornitore con lo stesso codice",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			if (!fornitoreSing.insertFornitore(fornitoreSave))
			{
				dialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore durante la creazione\n" +
								"dell'anagrafica del nuovo fornitore",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			dialogCreator.showAlertDialog("",
					"L'anagrafica del nuovo fornitore è stata inserita correttamente",
					"", Alert.AlertType.INFORMATION);
		}
		else
		{
			if (!fornitoreSing.updateFornitore(fornitoreSave))
			{
				dialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore durante la modifica\n" +
								"dell'anagrafica del fornitore selezionato",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			dialogCreator.showAlertDialog("",
					"L'anagrafica del fornitore è stata modificata correttamente",
					"", Alert.AlertType.INFORMATION);
		}
		
		fornitoreSing = FornitoreSing.getInstance(true);
		fillListaFornitori(filtraFornitori(jtf_ricerca.getText().trim()));
		restoreAnagraficaState();
	}
	
	private boolean checkDatiSave(String codice, String nome, String mail, String msds_mail)
	{
		if (codice.isEmpty() || nome.isEmpty() || mail.isEmpty())
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Mancano dei dati per poter procedere.\n" +
							"I dati obbligatori sono:\n" +
							"-Codice\n" +
							"-Nome\n" +
							"-Mail",
					"", Alert.AlertType.WARNING);
			
			return false;
		}
		
		if (!isCodiceOk(codice))
		{
			dialogCreator.showAlertDialog("Attenzione",
					"Codice del fornitore errato.\n" +
							"Sono accettati solo numeri maggiori di venti milioni",
					"", Alert.AlertType.WARNING);
			
			return false;
		}
		
		for (String s : mail.split(","))
			if (!isMailOk(s))
			{
				dialogCreator.showAlertDialog("Attenzione",
						"La seguente mail non ha il formato corretto: " + s,
						"", Alert.AlertType.WARNING);
				
				return false;
			}
		
		if (!msds_mail.isEmpty())
			for (String s : msds_mail.split(","))
				if (!isMailOk(s))
				{
					dialogCreator.showAlertDialog("Attenzione",
							"La seguente mail non ha il formato corretto: " + s,
							"", Alert.AlertType.WARNING);
					
					return false;
				}
		
		return true;
	}
	
	private boolean isCodiceOk(String codice)
	{
		try
		{
			long l = Long.parseLong(codice);
			
			return l > 20000000;
		}
		catch (NumberFormatException e)
		{
			return false;
		}
	}
	
	private boolean isMailOk(String mail)
	{
		String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\."+
				"[a-zA-Z0-9_+&*-]+)*@" +
				"(?:[a-zA-Z0-9-]+\\.)+[a-z" +
				"A-Z]{2,7}$";
		
		return Pattern.compile(emailRegex).matcher(mail).matches();
	}
	
	@FXML
	private void eliminaBtnClick(MouseEvent me)
	{
		FornitoreTRow sel_row = jt_ricerca.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		boolean b_res = dialogCreator.showConfirmDialog("Attenzione",
				"Sei sicuro di voler eliminare il fornitore selezionato?",
				"", "Si", "No");
		
		if (!b_res)
			return;
		
		if (!fornitoreSing.deleteFornitore(sel_row.getCodice()))
		{
			dialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'eliminazione del fornitore selezionato",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		fornitoreSing = FornitoreSing.getInstance(true);
		fillListaFornitori(filtraFornitori(jtf_ricerca.getText().trim()));
		restoreAnagraficaState();
	}
	
	@FXML
	private void nuovoBtnClick(MouseEvent me)
	{
		jtf_codice.setText("");
		jtf_nome.setText("");
		jta_mail.setText("");
		jta_msds_mail.setText("");
		jtf_telefono.setText("");
		
		jtf_codice.setDisable(false);
		jtf_nome.setDisable(false);
		jtf_nome.setEditable(true);
		jtf_telefono.setDisable(false);
		jtf_telefono.setEditable(true);
		jta_mail.setDisable(false);
		jta_mail.setEditable(true);
		jta_msds_mail.setDisable(false);
		jta_msds_mail.setEditable(true);
		jb_elimina.setDisable(true);
		jb_salva.setDisable(false);
		
		setPermessi();
	}
	
	@FXML
	private void jtfRicercaKeyReleased(KeyEvent ke)
	{
		fillListaFornitori(filtraFornitori(jtf_ricerca.getText().trim()));
	}
	
	private ArrayList<Fornitore> filtraFornitori(String filtro)
	{
		ArrayList<Fornitore> al_out = new ArrayList<>();
		
		if (filtro.isEmpty())
			return fornitoreSing.getListaFornitori();
		
		String[] s_split = filtro.toUpperCase().split(" ");
		
		for (Fornitore fornitore : fornitoreSing.getListaFornitori())
		{
			boolean to_insert = false;
			boolean[] inserire = new boolean[s_split.length];
			
			for (int i = 0; i < s_split.length; i++)
				inserire[i] = fornitore.getNome().contains(s_split[i]) || fornitore.getCodice().contains(s_split[i]);
			
			to_insert = inserire[0];
			
			for (int i = 1; i < inserire.length; i++)
				to_insert = to_insert && inserire[i];
			
			if (to_insert)
				al_out.add(fornitore);
		}
		
		return al_out;
	}
	
	private void restoreAnagraficaState()
	{
		jtf_codice.setText("");
		jtf_nome.setText("");
		jta_mail.setText("");
		jta_msds_mail.setText("");
		jtf_telefono.setText("");
		
		jtf_codice.setDisable(true);
		jtf_nome.setDisable(true);
		jtf_telefono.setDisable(true);
		jta_mail.setDisable(true);
		jta_msds_mail.setDisable(true);
		jb_elimina.setDisable(true);
		jb_salva.setDisable(true);
		jb_nuovo.setDisable(false);
		
		setPermessi();
	}
}