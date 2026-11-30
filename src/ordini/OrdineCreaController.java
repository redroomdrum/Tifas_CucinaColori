package ordini;

import cucinacolorigestione.beans.Prodotto;
import fornitore.beans.Fornitore;
import javafx.beans.value.ObservableValueBase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import jfx_table_row.ImageColumn;
import jfx_table_row.OrdineCreaOrdineTRow;
import jfx_table_row.OrdineCreaRicercaTRow;
import metodiFX.login.beans.UserData;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import my.metodi.*;
import my.rmi.beans.MailContent;
import my.rmi.exception.MailAddressNotValidException;
import my.rmi.mail.main.InviaMail;
import network.NetLogger;
import network.beans.LogType;
import sing.FornitoreSing;
import sing.ListaProdottiSing;

import java.net.URL;
import java.sql.SQLException;
import java.util.*;

public class OrdineCreaController implements Initializable
{
	private final ListaProdottiSing lp = ListaProdottiSing.getInstance();
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final UserData utente = UserSing.getInstance(false, "").getUtenteLoggato();
	private final Metodi metodi = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	private String id_ordine_del = null;
	
	@FXML
	private TextField jtf_prodotto;
	@FXML
	private TableView<OrdineCreaRicercaTRow> jt_prod_search;
	@FXML
	private TableColumn<OrdineCreaRicercaTRow, String> colSearchCodice;
	@FXML
	private TableColumn<OrdineCreaRicercaTRow, String> colSearchNome;
	@FXML
	private TableColumn<OrdineCreaRicercaTRow, String> colSearchFornitore;
	@FXML
	private TextField jtf_qta;
	@FXML
	private Button jb_inserisci;
	@FXML
	private TableView<OrdineCreaOrdineTRow> jt_prod_ins;
	@FXML
	private TableColumn<OrdineCreaOrdineTRow, String> colInsCodice;
	@FXML
	private TableColumn<OrdineCreaOrdineTRow, String> colInsNome;
	@FXML
	private TableColumn<OrdineCreaOrdineTRow, String> colInsQta;
	@FXML
	private TableColumn<OrdineCreaOrdineTRow, ImageView> colInsRemoveRow;
	@FXML
	private Button jb_insert_ordine;
	@FXML
	private CheckBox jchek_send_mail;
	@FXML
	private TextArea jta_note;
	@FXML
	private Label jl_ordine;
	@FXML
	private Button jb_elimina_ordine;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String id_ordine)
	{
		id_ordine_del = id_ordine;
		setTableRicercaProdotti();
		setTableOrdineProdotti();
		
		if (id_ordine_del != null)
			setViewForEditDelete();
		else
			jb_elimina_ordine.setVisible(false);
	}
	
	private void setViewForEditDelete()
	{
		jl_ordine.setText("Modifica ordine numero " + id_ordine_del);
		jt_prod_search.setDisable(true);
		jtf_prodotto.setDisable(true);
		jtf_qta.setDisable(true);
		jchek_send_mail.setSelected(false);
		jchek_send_mail.setDisable(true);
		jta_note.setDisable(true);
		jb_inserisci.setDisable(true);
		jb_insert_ordine.setText("Modifica ordine");
		jb_elimina_ordine.setVisible(true);
		fillTableEditDeleteProd();
	}
	
	private void fillTableEditDeleteProd()
	{
		ArrayList<OrdineCreaOrdineTRow> al_data = new ArrayList<>();
		String sql_select = "SELECT po.id_prodotto, ap.nome, po.qta_ordine, f.nome "
				+ "FROM prodotti_ordine po, archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
				+ "WHERE po.id_prodotto = ap.codice "
				+ "AND po.id_prodotto = ap2f.codice_prodotto "
				+ "AND po.codice_fornitore = ap2f.codice_fornitore "
				+ "AND ap.codice = ap2f.codice_prodotto "
				+ "AND f.codice = ap2f.codice_fornitore "
				+ "AND f.codice = po.codice_fornitore "
				+ "AND po.id = " + id_ordine_del + " "
				+ "AND po.attivo = 't' "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap2f.attivo = 't' "
				+ "ORDER BY ap.nome";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
				{
					OrdineCreaOrdineTRow row = new OrdineCreaOrdineTRow();
					
					row.setCodice(tm_res.get("po.id_prodotto"));
					row.setNome(tm_res.get("ap.nome"));
					row.setQta(Double.toString(metodi.approssimaDouble(Double.parseDouble(tm_res.get("po.qta_ordine")), 2)));
					row.setFornitore(tm_res.get("f.nome"));
					
					ImageColumn imgC_remove = new ImageColumn();
					ImageView img_remove = new ImageView();
					
					img_remove.setImage(new Image("img/remove_item.png"));
					imgC_remove.setImage(img_remove);
					
					row.setImg(imgC_remove);
					
					al_data.add(row);
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo fillTableEditDeleteProd in OrdineCreaController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
			
			DialogCreator.showAlertDialog("Errore",
					"Errore durante il caricamento dei prodotti dell'ordine",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		ObservableList<OrdineCreaOrdineTRow> data = FXCollections.observableArrayList(al_data);
		
		jt_prod_ins.setItems(data);
	}
	
	private void setTableRicercaProdotti()
	{
		jt_prod_search.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_prod_search.getItems().clear();
		
		colSearchCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colSearchNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colSearchFornitore.setCellValueFactory(new PropertyValueFactory<>("fornitore"));
	}
	
	private void setTableOrdineProdotti()
	{
		jt_prod_ins.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_prod_ins.getSelectionModel().setCellSelectionEnabled(true);
		jt_prod_ins.getItems().clear();
		
		colInsCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colInsNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colInsQta.setCellFactory(TextFieldTableCell.forTableColumn());
		colInsQta.setCellValueFactory(new PropertyValueFactory<>("qta"));
		colInsQta.setOnEditCommit((TableColumn.CellEditEvent<OrdineCreaOrdineTRow, String> event) ->
		{
			event.getTableView().getItems().get(event.getTablePosition().getRow()).setQta(event.getNewValue());
		});
		colInsRemoveRow.setCellValueFactory((TableColumn.CellDataFeatures<OrdineCreaOrdineTRow, ImageView> param) ->
				new ObservableValueBase<ImageView>()
				{
					@Override
					public ImageView getValue()
					{
						return param.getValue().getImg().getImage();
					}
				});
	}
	
	@FXML
	private void jtfProdottoKeyReleased(KeyEvent event)
	{
		String prod_search = jtf_prodotto.getText().trim();
		
		if (prod_search.isEmpty())
			jt_prod_search.getItems().clear();
		else
		{
			prod_search = prod_search.toUpperCase();
			
			ArrayList<OrdineCreaRicercaTRow> al_data = new ArrayList<>();
			// MG  archivio_prodotti2fornitore   
			ArrayList<Prodotto> v_res = lp.getProdottiRicerca(prod_search, true, true);
			
			if (!v_res.isEmpty())
				for (Prodotto p : v_res)
				{
					OrdineCreaRicercaTRow row = new OrdineCreaRicercaTRow();
					
					row.setCodice(p.getCodice());
					row.setNome(p.getNome());
					row.setFornitore(p.getFornitore());
					
					al_data.add(row);
				}
			
			ObservableList<OrdineCreaRicercaTRow> data = FXCollections.observableArrayList(al_data);
			
			jt_prod_search.setItems(data);
		}
	}
	
	@FXML
	private void inserisciBtnClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_prod_search.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Nessun prodotto selezionato",
					"",
					Alert.AlertType.WARNING);
			
			return;
		}
		
		String qta = jtf_qta.getText().trim();
		
		try
		{
			double d_qta_temp = Double.parseDouble(qta.replace(",", "."));
			
			if (d_qta_temp <= 0)
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Quantità inserita non valida",
						"La quantità del prodotto deve essere un numero maggiore di zero",
						Alert.AlertType.WARNING);
				
				return;
			}
		}
		catch (NumberFormatException ex)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Quantità inserita non valida",
					"La quantità del prodotto deve essere un numero maggiore di zero",
					Alert.AlertType.WARNING);
			
			return;
		}
		
		if (!checkSameFornitore(sel_row.getFornitore()))
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Il fornitore del prodotto selezionato è diverso da quello dei prodotti già presenti nell'ordine",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		if (isProdottoPresente(sel_row.getCodice()))
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Il prodotto selezionato è già presente nell'ordine",
					"",
					Alert.AlertType.WARNING);
			
			return;
		}
		
		OrdineCreaOrdineTRow new_prod_row = new OrdineCreaOrdineTRow();
		
		new_prod_row.setCodice(sel_row.getCodice());
		new_prod_row.setNome(sel_row.getNome());
		new_prod_row.setQta(Double.toString(metodi.approssimaDouble(Double.parseDouble(qta), 2)));
		new_prod_row.setFornitore(sel_row.getFornitore());
		
		ImageColumn imgC_remove = new ImageColumn();
		ImageView img_remove = new ImageView();
		
		img_remove.setImage(new Image("img/remove_item.png"));
		imgC_remove.setImage(img_remove);
		
		new_prod_row.setImg(imgC_remove);
		
		jt_prod_ins.getItems().add(new_prod_row);
	}
	
	private boolean checkSameFornitore(String fornitore)
	{
		if (jt_prod_ins.getItems().isEmpty())
			return true;
		
		for (OrdineCreaOrdineTRow row : jt_prod_ins.getItems())
			if (!row.getFornitore().equals(fornitore))
				return false;
		
		return true;
	}
	
	private boolean isProdottoPresente(String codice)
	{
		if (jt_prod_ins.getItems().isEmpty())
			return false;
		
		for (OrdineCreaOrdineTRow row : jt_prod_ins.getItems())
			if (row.getCodice().equals(codice))
				return true;
		
		return false;
	}
	
	private Fornitore getFornitoreOrdine()
	{
		if (jt_prod_ins.getItems().isEmpty())
			return null;
		
		return fornitoreSing.getFornitoreByNome(jt_prod_ins.getItems().get(0).getFornitore());
	}
	
	private void inserisciOrdine()
	{
		if (jt_prod_ins.getItems().isEmpty())
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Non è stato inserito alcun prodotto.\nImpossibile procedere con l'ordine",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		if (!checkQta())
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Le quantità inserite per certi prodotti non sono valide.\n"
							+ "Sono accettati solo nuemeri maggiori di zero",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		boolean send_mail = jchek_send_mail.isSelected();
		String note_mail = jta_note.getText().trim();
		MailSender mailSender = new MailSender("CucinaColori");
		Integer new_order_id = getNextIdOrdine();
		
		if (new_order_id == null)
		{
			DialogCreator.showAlertDialog("Errore",
					"Errore durante la creazione dell'ordine",
					"Si è verificato un errore durante la creazione dell'ordine",
					Alert.AlertType.ERROR);
			
			return;
		}
		
		Fornitore fornitore = getFornitoreOrdine();
		
		if (fornitore == null)
		{
			DialogCreator.showAlertDialog("Errore",
					"Errore durante la creazione dell'ordine",
					"Si è verificato un errore durante la creazione dell'ordine",
					Alert.AlertType.ERROR);
			
			return;
		}
		
		for (OrdineCreaOrdineTRow row : jt_prod_ins.getItems())
			if (!insertOrdine(new_order_id,
					row.getCodice(),
					metodi.approssimaDouble(Double.parseDouble(row.getQta().replace(",", ".")), 2),
					fornitore.getCodice(),
					utente.getUsername()))
			{
				DialogCreator.showAlertDialog("Errore",
						"Errore durante la creazione dell'ordine",
						"Si è verificato un errore durante la creazione dell'ordine",
						Alert.AlertType.ERROR);
				
				return;
			}
		
		if (send_mail)
		{
			InviaMail inviaMail = InviaMail.getInstance();
			MailContent mailContent = new MailContent();
			mailContent.setSender("tifas");
			
			String oggetto = "ordine numero: " + new_order_id;
			
			if (fornitore.getNome().equals("ZAITEX"))
				oggetto += " - magazzino Villaguardia";
			
			try
			{
				mailContent.setHtml(true);
				mailContent.composeMail(oggetto, getTestoMail(new ArrayList<>(jt_prod_ins.getItems()), note_mail), getListaDestinatari(fornitore),getListaCC(new ArrayList<>(jt_prod_ins.getItems()), fornitore));
				//mailContent.composeMail(oggetto, getTestoMail2(new ArrayList<>(jt_prod_ins.getItems()), note_mail), new ArrayList<String>(Arrays.asList("e.carrer@tifas.it")),new ArrayList<String>(Arrays.asList("e.carrer@tifas.it")),new ArrayList<String>(Arrays.asList("e.carrer@tifas.it")));
			
			}
			catch (MailAddressNotValidException e)
			{
				DialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore durante l'invio della mail dell'ordine",
						"",
						Alert.AlertType.ERROR);
				
				return;
			}
			
			inviaMail.send(mailContent);
			
			/*MyMail mail = new MyMail();
			String oggetto = "ordine numero: " + new_order_id;
			
			if (fornitore.getNome().equals("ZAITEX"))
				oggetto += " - magazzino Villaguardia";
			
			mail.setOggetto(oggetto);
			mail.setTesto(getTestoMail(new ArrayList<>(jt_prod_ins.getItems()), note_mail));
			mail.setDestinatari(getListaDestinatari(fornitore));
			mail.setDestCopia(getListaCC(new ArrayList<>(jt_prod_ins.getItems()), fornitore));
			
			if (!mailSender.sendHTMLMail(mail, "CucinaColori", "tifas"))
			{
				DialogCreator.showAlertDialog("Errore",
						"Si è verificato un errore durante l'invio della mail dell'ordine",
						"",
						Alert.AlertType.ERROR);
				
				return;
			}*/
			
		}
		
		DialogCreator.showAlertDialog("",
				"Ordine inserito correttamente",
				"", Alert.AlertType.INFORMATION);
		
		Stage stage = (Stage) jb_insert_ordine.getScene().getWindow();
		
		stage.close();
	}
	
	
	
	private void modificaOrdine()
	{
		if (jt_prod_ins.getItems().isEmpty())
		{
			boolean b_res = DialogCreator.showConfirmDialog("",
					"Nessun prodotto presente nell'ordine.\n"
							+ "Vuoi eliminare l'intero ordine?",
					"", "Si", "No");
			
			if (b_res)
				eliminaOrdineBtnClick(null);
			
			return;
		}
		
		if (!checkQta())
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Le quantità inserite per certi prodotti non sono valide.\n"
							+ "Sono accettati solo numeri maggiori di zero",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		ArrayList<String> al_no_update = new ArrayList<>();
		
		for (OrdineCreaOrdineTRow row : jt_prod_ins.getItems())
		{
			String codice = row.getCodice();
			String nome = row.getNome();
			String fornitore = fornitoreSing.getFornitoreByNome(row.getFornitore()).getCodice();
			
			if (!updateQtaOrdine(codice, fornitore, Double.toString(metodi.approssimaDouble(Double.parseDouble(row.getQta()), 2))))
				al_no_update.add(codice + " - " + nome);
		}
		
		if (!al_no_update.isEmpty())
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Non è stato possibile aggiornare alcune quantità dell'ordine",
					"Ai seguenti prodotti non è stato possibile aggiornare la quantità ordinata:\n"
							+ String.join("\n", al_no_update),
					Alert.AlertType.WARNING);
			fillTableEditDeleteProd();
			
			return;
		}
		
		DialogCreator.showAlertDialog("",
				"Ordine modificato correttamente",
				"", Alert.AlertType.INFORMATION);
		
		Stage stage = (Stage) jb_insert_ordine.getScene().getWindow();
		
		stage.close();
	}
	
	private boolean checkQta()
	{
		for (OrdineCreaOrdineTRow row : jt_prod_ins.getItems())
		{
			try
			{
				double d_qta = Double.parseDouble(row.getQta().replace(",", "."));
				
				if (d_qta <= 0)
					return false;
			}
			catch (NumberFormatException ex)
			{
				return false;
			}
		}
		
		return true;
	}
	
	private boolean updateQtaOrdine(String codice_prodotto, String codice_fornitore, String new_qta)
	{
		String sql_update = "UPDATE prodotti_ordine "
				+ "SET qta_ordine = " + new_qta + " "
				+ "WHERE id = " + id_ordine_del + " "
				+ "AND id_prodotto = '" + codice_prodotto + "' "
				+ "AND codice_fornitore = '" + codice_fornitore + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo updateQtaOrdine in OrdineCreaController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_update);
			
			return false;
		}
	}
	
	@FXML
	private void inserisciOrdineBtnClick(MouseEvent event)
	{
		if (id_ordine_del == null)
			inserisciOrdine();
		else
			modificaOrdine();
	}
	
	private Integer getNextIdOrdine()
	{
		String sql_select = "SELECT MAX(id) "
				+ "FROM prodotti_ordine";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			if (v_res == null || v_res.isEmpty())
				return null;
			
			if (v_res.get(0).get("MAX(id)") == null || v_res.get(0).get("MAX(id)").isEmpty())
				return null;
			
			return Integer.parseInt(v_res.get(0).get("MAX(id)")) + 1;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getNextIdOrdine in OrdineCreaController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
			
			return null;
		}
	}
	
	private boolean insertOrdine(int id_ordine, String id_prodotto, double qta, String codice_fornitore, String username)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
			TreeMap<String, String> tm_row = new TreeMap<>();
			
			tm_row.put("id", Integer.toString(id_ordine));
			tm_row.put("id_prodotto", id_prodotto);
			tm_row.put("qta_ordine", Double.toString(metodi.approssimaDouble(qta, 2)));
			tm_row.put("codice_fornitore", codice_fornitore);
			tm_row.put("utente_inserimento", username);
			
			al_row.add(tm_row);
			
			con.insertAl(al_row, "prodotti_ordine");
			con.close();
			
			return true;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo insertOrdine in OrdineCreaController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
			
			return false;
		}
	}
	
	@FXML
	private void jtProdottiRicercaMouseClick(MouseEvent event)
	{
		OrdineCreaRicercaTRow sel_row = jt_prod_search.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		jtf_qta.setText("");
		jtf_qta.requestFocus();
	}
	
	@FXML
	private void jtProdottiOrdineMouseClick(MouseEvent event)
	{
		ObservableList<TablePosition> al_cells_sel = jt_prod_ins.getSelectionModel().getSelectedCells();
		
		if (al_cells_sel == null || al_cells_sel.isEmpty())
			return;
		
		TablePosition sel_cell = al_cells_sel.get(0);
		
		if (sel_cell.getColumn() != 3)
			return;
		
		OrdineCreaOrdineTRow row_sel = jt_prod_ins.getItems().get(sel_cell.getRow());
		
		if (row_sel == null)
			return;
		
		if (id_ordine_del != null)
		{
			if (!canDeleteOrdine(row_sel.getCodice(), fornitoreSing.getFornitoreByNome(row_sel.getFornitore()).getCodice()))
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Non è possibile cancellare il prodotto selezionato dall'ordine" +
								"\nin quanto è già stato registrato un suo arrivo",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			String sql_update = "UPDATE prodotti_ordine "
					+ "SET attivo = 'f', ts_eliminazione = now(), utente_eliminazione = '" + utente.getUsername() + "' "
					+ "WHERE id = " + id_ordine_del + " "
					+ "AND id_prodotto = '" + row_sel.getCodice() + "' "
					+ "AND codice_fornitore = '" + fornitoreSing.getFornitoreByNome(row_sel.getFornitore()).getCodice() + "'";
			
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				
				con.update(sql_update);
				con.close();
			}
			catch (SQLException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo getNextIdOrdine in OrdineCreaController");
				netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_update);
				
				DialogCreator.showAlertDialog("Errore",
						"Errore eliminazione prodotto",
						"Si è verificato un errore durante l'eliminazione del prodotto per l'ordine selezionato",
						Alert.AlertType.ERROR);
				
				return;
			}
		}
		
		jt_prod_ins.getItems().remove(row_sel);
	}
	
	@FXML
	private void jtfQtaKeyReleased(KeyEvent event)
	{
		if (event.getCode() == KeyCode.ENTER)
			if (!jtf_qta.getText().trim().isEmpty() && jt_prod_search.getSelectionModel().getSelectedItem() != null)
				inserisciBtnClick(null);
	}
	
	private String getTestoMail_old(ArrayList<OrdineCreaOrdineTRow> al_prod, String note)
	{
		String testo = "<p>Alla cortese attenzione dell'ufficio vendite.<br/>" +
				"Vogliate inviarci i seguenti prodotti:<br><br>";
		
		for (OrdineCreaOrdineTRow row : al_prod)
			testo += "<b> - " + row.getNome() + ": " + row.getQta() + " kg</b><br/>";
		
		if (note != null && !note.isEmpty())
			testo += "<br/>" + note + "<br/>";
		
		testo += "</p><br/>"
				/*+ "<b>ATTENZIONE:</b> Si richiede cortesemente, fino a nuove disposizioni, di non consegnare la merce il venerd&igrave; "
				+ "in quanto l'azienda rimarr&agrave; chiusa."
				+ "<br/>"*/
				+ "<br/>"
				+ "<b>CONDIZIONI DI FORNITURA - CONFORMIT&Agrave; DEI PRODOTTI</b><br/>"
				+ "<p>Con la consegna dei prodotti oggetto del presente ordine, confermate che gli stessi "
				+ "non contengono intenzionalmente le sostanze elencate nella MRSL ZDHC Version 2.0 2020 "
				+ "(<a href=\"https://mrsl.roadmaptozero.com/mrsl/MRSL2_0/export_pdf.php?complex=1&lang=1\">"
				+ "https://mrsl.roadmaptozero.com/mrsl/MRSL2_0/export_pdf.php?complex=1&lang=1</a>).<br/><br/>"
				+ "Confermate inoltre che ove le stesse siano presenti come impurezze esse "
				+ "sono al di sotto dei seguenti limiti:"
				+ "<ul>"
				+ "<li>"
				+ "<b>PFC (short and long chains) < 2 mg/kg,</b> come richiesto dal marchio Burberry e "
				+ "dal marchio Kering nelle rispettive MRSL;"
				+ "</li>"
				+ "<li>"
				+ "<b>Clorofenoli < 10 mg/kg,</b> come da nostra specifica richiesta in deroga alla MRSL di ZDHC;"
				+ "</li>"
				+ "<li>"
				+ "<b>APEO <50 mg/kg,</b> come da nostra specifica richiesta in deroga alla MRSL di ZDHC;"
				+ "</li>"
				+ "<li>"
				+ "<b>Chinolina <500 mg/kg,</b> come da nostra specifica richiesta in deroga alla MRSL di ZDHC;"
				+ "</li>"
				+ "<li>"
				+ "<b>Somma di Anilina libera e per scissione riduttiva <500 mg/kg,</b> "
				+ "come da nostra specifica richiesta in deroga alla MRSL di ZDHC;"
				+ "</li>"
				+ "<li>"
				+ "<b>Somma di p-fenilendiammina libera e per scissione riduttiva <500 mg/kg,</b> "
				+ "come da nostra specifica richiesta in deroga alla MRSL di ZDHC;"
				+ "</li>"
				+ "</ul>"
				+ "In adempimento alle richieste del marchio Inditex, i prodotti ricevuti devono rispettare i requisiti del "
				+ "documento GTW (acronimo di Green to Wear) e saranno accompagnati, se pertinenti, dalle "
				+ "evidenze di adempimento richieste in Tabella 1. Confermate inoltre che le condizioni applicative riportate "
				+ "nelle Schede Tecniche, consentono di rispettare i limiti previsti sull'articolo finito dal documento CTW "
				+ "(acronimo di Clear to Wear).<br/><br/>"
				+ "Rispettano, inoltre, i requisiti del Regolamento Reach in particolare agli allegati XIV, XV, XVII in merito "
				+ "al contenuto di sostanze ristrette; qualsiasi sostanza indicata nella lista SVHC &egrave; al di sotto dello 0.1% in peso e "
				+ "tale indicazione &egrave; coerente con quanto riportato nelle relative schede di sicurezza.<br/>"
				+ "Nel caso in cui abbiate evidenze della non conformit&agrave; (palese o sospetta) della merce ai requisiti "
				+ "richiesti siete pregati di scrivere a "
				+ "<a href=\"mailto:tifasspa@virgilio.it\">tifasspa@virgilio.it</a>, "
				+ "<a href=\"mailto:domenico@tifas.it\">domenico@tifas.it</a>, "
				+ "<a href=\"mailto:e.scudella@elleacitilab.com\">e.scudella@elleaciti.com</a><br/>"
				+ "</p><br/>"
				+ "<b>CONDIZIONI DI FORNITURA - CODIFICA E NUMERO DEI LOTTI</b><br/>"
				+ "<p>"
				+ "Al fine di garantire la tracciabilit&agrave; e di razionalizzare gli acquisti, siete pregati, ove possibile, di "
				+ "consegnare un unico lotto per fornitura accompagnato dal numero di lotto del Vostro fornitore se si tratta di una rivendita.<br/>"
				+ "Se vi fosse possibile consegnare lo stesso lotto della consegna precedente (fermo restando che tale "
				+ "lotto sia prodotto con stessi lotti di materia prima dello stesso fornitore), o un numero diverso ma corrispondente "
				+ "allo stesso lotto dei vostri fornitori, siete pregati di indicarcelo nei documenti di trasporto o in documentazione allegata.<br/><br/>"
				+ "<b>La spedizione dell'ordine sopra riportato implica che avete compreso e accettato le condizioni "
				+ "sopra riportate.</b><br/>"
				+ "</p>"
				+ "<p>Questa e-mail &egrave; stata generata automaticamente ed inviata da un indirizzo di posta elettronica 'No Reply', <br>"
				+ " non &egrave; quindi possibile rispondere direttamente, per qualsiasi richiesta non relativa alla conformit&agrave; del prodotto <br>"
				+ " utilizzare gentilmente l'indirizzo: <a href=\"mailto:domenico@tifas.it\">domenico@tifas.it</a></p> "
				+ "<p>Ringraziandovi anticipatamente per la vostra cortese collaborazione, porgiamo i nostri pi&ugrave; cordiali saluti<br><br>"
				+ "Domenico De Blasio<br/>x Ti.F.A.S. spa</p>";
		
		return testo;
	}
	
	private String getTestoMail(ArrayList<OrdineCreaOrdineTRow> al_prod, String note)
	{
		String testo = "<p>Alla cortese attenzione dell'ufficio vendite.<br/>" +
				"Vogliate inviarci i seguenti prodotti chimici:<br><br>";
		
		for (OrdineCreaOrdineTRow row : al_prod)
			testo += "<b> - " + row.getNome() + ": " + row.getQta() + " kg</b><br/>";
		
		if (note != null && !note.isEmpty())
			testo += "<br/>" + note + "<br/>";
		
		testo += "</p><br/>"
				+ "<br/>"
				+ "<b>CONDIZIONI DI FORNITURA - CONFORMITA' DEI CHIMICI</b><br/>"
				+ "<p>Con la consegna dei prodotti oggetto del presente ordine,confermate che gli stessi "
				+ "soddisfano le disposizioni piu' stringenti tra la MRSL ZDCH 3.1 e la Scheda Tecnica For Textile n.24,"
				+ "oltre che i sottostanti limiti:"
				+ "<ul>"
				+ "<li>"
				+ "contenuto di Formaldeide < ai 65 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Clorofenoli (PCP, TeCP e TriCP) < ai 5 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Ortofenilfenolo (OPP) < ai 50 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Ftalati < ai 5 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Benzeni e Tolueni clorurati < ai 5 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Chinolina < ai 500 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Bisfenoli (A, B, S, F, AF, P) e derivati bisfenolici < ai 10 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Coloranti Allergenici e Coloranti Cancerogeni < ai 15 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Ammine Aromatiche Cancerogene < ai 50 mg/kg nei coloranti acidi e premetalizzati"
				+ "</li>"
				+ "<li>"
				+ "contenuto di anilina libera e per scissione riduttiva (somma) <  500 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di p-fenilendiammina libera e per scissione riduttiva (somma) < ai 500 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di APs e di APEOs (per somma) < ai 250 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di Composti Organoclorurati (per somma) < ai 5 mg/kg"
				+ "</li>"
				+ "<li>"
				+ "contenuto di diisocianati < allo 0,1% in peso"
				+ "</li>"
				+ "</ul>"
				+ "<br/>"
				+ "Confermate che non sono contenutene sostanze estremamente preoccupanti (SVHC) "
				+ "e che sono rispettati i requisiti della California Proposition 65 e del Regolamento Reach "
			+ "(in particolare agli allegati XIV, XV, XVII).<br/><br/>"
			+ "Nel caso in cui abbiate evidenze della non conformit&agrave; (palese o sospetta) della merce ai requisiti "
			+ "richiesti siete pregati di scrivere a "
			+ "<a href=\"mailto:s.aschini@tifas.it\">s.aschini@tifas.it</a><br/>,"
			+ "<a href=\"mailto:r.clerici@tifas.it\">r.clerici@tifas.it</a><br/>,"
			+ "<a href=\"mailto:tifasspa@virgilio.it\">tifasspa@virgilio.it</a>, "
			+ "<a href=\"mailto:domenico@tifas.it\">domenico@tifas.it</a> "
			+ "</p><br/>"
			+ "<b>CONDIZIONI DI FORNITURA - CODIFICA E NUMERO DEI LOTTI</b><br/>"
			+ "<p>"
			+ "Al fine di garantire la tracciabilit&agrave; e di razionalizzare gli acquisti, siete pregati, ove possibile, di "
			+ "consegnare un unico lotto per fornitura accompagnato dal numero di lotto del Vostro fornitore se si tratta di una rivendita.<br/>"
			+ "SSe possibile, vi invitiamo a consegnare lo stesso lotto della consegna precedente (fermo restando "
			+ "che  le condizioni di fabbricazioni siano identiche)."
			+ "<br/><br/>"
			+ "<b>La spedizione dell'ordine sopra riportato implica che avete compreso e accettato le condizioni "
			+ "sopra riportate.</b><br/>"
			+ "</p>"
			+ "<p>Questa e-mail &egrave; stata generata automaticamente ed inviata da un indirizzo di posta elettronica 'No Reply', <br>"
			+ " non &egrave; quindi possibile rispondere direttamente, per qualsiasi richiesta non relativa alla conformit&agrave; del prodotto <br>"
			+ " utilizzare gentilmente l'indirizzo: <a href=\"mailto:domenico@tifas.it\">domenico@tifas.it</a></p> "
			+ "<p>Ringraziandovi anticipatamente per la vostra cortese collaborazione, porgiamo i nostri pi&ugrave; cordiali saluti<br><br></p>";
		
		return testo;
	}
	
	private ArrayList<String> getListaDestinatari(Fornitore f)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		for (String s : f.getEmail().split(","))
	        al_out.add(s.trim());
		
		return al_out;
	}
	
	private ArrayList<String> getListaCC(ArrayList<OrdineCreaOrdineTRow> al_prod, Fornitore fornitore)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		//al_out.add("paolo@tifas.it");
		al_out.add("s.aschini@tifas.it");
		al_out.add("r.clerici@tifas.it");
		al_out.add("g.madeo@tifas.it");
		al_out.add("domenico@tifas.it");
		al_out.add("tifas@tifas.it");
		al_out.add("a.barca@tifas.it");
		
		if (hasProdottoManutenzione(al_prod, fornitore))
		{
			al_out.add("officina@tifas.it");
			al_out.add("martinelli@tifas.it");
		}
		
		return al_out;
	}
	
	private boolean hasProdottoManutenzione(ArrayList<OrdineCreaOrdineTRow> al_prod, Fornitore fornitore)
	{
		for (OrdineCreaOrdineTRow row : al_prod)
		{
			Prodotto prodotto = lp.getProdottoByCodici(row.getCodice(), fornitore.getCodice());
			
			if (prodotto != null && prodotto.getTipo().equals("manutenzione"))
				return true;
		}
		
		return false;
	}
	
	@FXML
	private void eliminaOrdineBtnClick(MouseEvent event)
	{
		if (!canDeleteOrdine(null, null))
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Non è possibile cancellare l'intero ordine in quanto\nè già stato registrato un arrivo per uno dei prodotti presenti",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		boolean b_res = DialogCreator.showConfirmDialogV2("",
				"Sei sicuro di voler eliminare tutto l'ordine selezionato?",
				"",
				"Si",
				"No");
		
		if (!b_res)
			return;
		
		String sql_update = "UPDATE prodotti_ordine "
				+ "SET attivo = 'f', ts_eliminazione = now(), utente_eliminazione = '" + utente.getUsername() + "' "
				+ "WHERE id = " + id_ordine_del;
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_update);
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo eliminaOrdineBtnClick in OrdineCreaController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_update);
			
			DialogCreator.showAlertDialog("Errore",
					"Errore eliminazione ordine",
					"Si è verificato un errore durante l'eliminazione dell'ordine selezionato",
					Alert.AlertType.ERROR);
			
			return;
		}
		
		DialogCreator.showAlertDialog("",
				"Ordine " + id_ordine_del + " eliminato correttamente",
				"", Alert.AlertType.INFORMATION);
		
		Stage stage = (Stage) jb_elimina_ordine.getScene().getWindow();
		
		stage.close();
	}
	
	private boolean canDeleteOrdine(String codice_prodotto, String codice_fornitore)
	{
		String sql_select = "SELECT * "
				+ "FROM prodotti_in "
				+ "WHERE id_ordine = " + id_ordine_del + " ";
		
		if (codice_prodotto != null)
			sql_select += "AND codice_prodotto = '" + codice_prodotto + "' ";
		
		if (codice_fornitore != null)
			sql_select += "AND codice_fornitore = '" + codice_fornitore + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res == null)
				return false;
			
			return al_res.isEmpty();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo canDeleteOrdine in OrdineCreaController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
			
			return false;
		}
	}
}