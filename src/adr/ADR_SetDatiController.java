package adr;

import adr.beans.ADR_Classi;
import adr.beans.ADR_Imballaggio;
import adr.beans.ADR_Trasporto;
import device.utils.CustomLogger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import sing.FornitoreSing;
import sing.SingADR;

import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class ADR_SetDatiController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final SingADR adr_sing = SingADR.getInstance(false);
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private String codice_prodotto = "";
	private String nome_prodotto = "";
	private String fornitore_prodotto = "";
	private String codice_fornitore = "";
	
	@FXML
	private Label jl_prod;
	@FXML
	private Button jb_salva;
	@FXML
	private Button jb_annulla;
	@FXML
	private ComboBox<String> jcb_classe;
	@FXML
	private ComboBox<String> jcb_trasporto;
	@FXML
	private ComboBox<String> jcb_imballaggio;
	@FXML
	private TextField jtf_numero_onu;
	@FXML
	private Label jl_classe_descr;
	@FXML
	private Label jl_trasporto_descr;
	@FXML
	private Label jl_imballaggio_descr;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String codice, String nome, String fornitore)
	{
		codice_prodotto = codice;
		nome_prodotto = nome;
		fornitore_prodotto = fornitore;
		codice_fornitore = FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice();
		
		jl_classe_descr.setText("");
		jl_imballaggio_descr.setText("");
		jl_trasporto_descr.setText("");
		
		setTitle();
		loadADRData();
		loadProdottoData();
	}
	
	private void setTitle()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT tipo "
					+ "FROM archivio_prodotti "
					+ "WHERE codice = '" + codice_prodotto + "'";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (!al_res.isEmpty())
			{
				String tipo = al_res.get(0).get("tipo");
				
				jl_prod.setText(tipo.substring(0, 1).toUpperCase() + tipo.substring(1) + ": " + codice_prodotto + " - " + nome_prodotto + " (" + fornitore_prodotto + ")");
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo setTitle in ADR_SetDatiController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private void loadADRData()
	{
		jcb_classe.getItems().clear();
		jcb_trasporto.getItems().clear();
		jcb_imballaggio.getItems().clear();
		
		jcb_classe.getItems().add("");
		jcb_trasporto.getItems().add("");
		jcb_imballaggio.getItems().add("");
		
		for (ADR_Classi adr_c : adr_sing.getClassi())
			jcb_classe.getItems().add(adr_c.getNumeroClasse());
		
		for (ADR_Trasporto adr_t : adr_sing.getTrasporti())
			jcb_trasporto.getItems().add(Integer.toString(adr_t.getNumeroCategoria()));
		
		for (ADR_Imballaggio adr_i : adr_sing.getImballaggi())
			jcb_imballaggio.getItems().add(Integer.toString(adr_i.getId()));
	}
	
	private void loadProdottoData()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT id_adr_classe, id_adr_trasporto, numero_onu, id_adr_imballaggio "
					+ "FROM archivio_prodotti2fornitore "
					+ "WHERE codice_prodotto = '" + codice_prodotto + "' "
					+ "AND codice_fornitore = '" + codice_fornitore + "'";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (!al_res.isEmpty())
			{
				TreeMap<String, String> tm_res = al_res.get(0);
				String id_adr_classe = tm_res.get("id_adr_classe");
				String id_adr_trasporto = tm_res.get("id_adr_trasporto");
				String id_adr_imballaggio = tm_res.get("id_adr_imballaggio");
				String numero_onu = tm_res.get("numero_onu");
				
				if (id_adr_classe != null)
					for (ADR_Classi adr_c : adr_sing.getClassi())
						if (adr_c.getId() == Integer.parseInt(id_adr_classe))
						{
							jcb_classe.getSelectionModel().select(adr_c.getNumeroClasse());
							jl_classe_descr.setText(adr_c.getDescrizione());
							
							break;
						}
				
				if (id_adr_trasporto != null)
					for (ADR_Trasporto adr_t : adr_sing.getTrasporti())
						if (adr_t.getId() == Integer.parseInt(id_adr_trasporto))
						{
							jcb_trasporto.getSelectionModel().select(Integer.toString(adr_t.getNumeroCategoria()));
							jl_trasporto_descr.setText(adr_t.getDescrizione());
							
							break;
						}
				
				if (id_adr_imballaggio != null)
					for (ADR_Imballaggio adr_i : adr_sing.getImballaggi())
						if (adr_i.getId() == Integer.parseInt(id_adr_imballaggio))
						{
							jcb_imballaggio.getSelectionModel().select(Integer.toString(adr_i.getId()));
							jl_imballaggio_descr.setText(adr_i.getDescrizione());
							
							break;
						}
				
				if (numero_onu != null)
					jtf_numero_onu.setText(numero_onu);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo loadProdottoData in ADR_SetDatiController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	@FXML
	private void salvaBtnClick(MouseEvent event)
	{
		String s_classe = jcb_classe.getSelectionModel().getSelectedItem();
		String s_trasporto = jcb_trasporto.getSelectionModel().getSelectedItem();
		String s_imballaggio = jcb_imballaggio.getSelectionModel().getSelectedItem();
		String s_numero_onu = jtf_numero_onu.getText();
		
		if (s_numero_onu != null && !s_numero_onu.trim().isEmpty())
		{
			s_numero_onu = s_numero_onu.trim();
			
			try
			{
				int i_onu = Integer.parseInt(s_numero_onu);
				
				if (i_onu < 1000 || i_onu > 9999)
				{
					dialogCreator.showAlertDialog("Attenzione",
							"Il campo \"numero ONU\" deve essere un numero intero di 4 cifre",
							"", Alert.AlertType.WARNING);
					
					return;
				}
			}
			catch (NumberFormatException ex)
			{
				dialogCreator.showAlertDialog("Attenzione",
						"Il campo \"numero ONU\"deve essere un numero intero di 4 cifre",
						"", Alert.AlertType.WARNING);
				
				return;
			}
		}
		else
			s_numero_onu = null;
		
		Integer id_classe = null;
		Integer id_trasporto = null;
		Integer id_imballaggio = null;
		
		if (s_classe != null && !s_classe.isEmpty())
			for (ADR_Classi adr_c : adr_sing.getClassi())
				if (adr_c.getNumeroClasse().equals(s_classe))
				{
					id_classe = adr_c.getId();
					
					break;
				}
		
		if (s_trasporto != null && !s_trasporto.isEmpty())
			for (ADR_Trasporto adr_t : adr_sing.getTrasporti())
				if (Integer.toString(adr_t.getNumeroCategoria()).equals(s_trasporto))
				{
					id_trasporto = adr_t.getId();
					
					break;
				}
		
		if (s_imballaggio != null && !s_imballaggio.isEmpty())
			id_imballaggio = Integer.parseInt(s_imballaggio);
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE archivio_prodotti2fornitore "
					+ "SET id_adr_classe = " + id_classe + ", id_adr_trasporto = " + id_trasporto + ", "
					+ "numero_onu = " + s_numero_onu + ", id_adr_imballaggio = " + id_imballaggio + " "
					+ "WHERE codice_prodotto = '" + codice_prodotto + "' "
					+ "AND codice_fornitore = '" + codice_fornitore + "'";
			
			con.update(sql_update);
			con.close();
			
			Stage stage = (Stage) jb_salva.getScene().getWindow();
			
			stage.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo salvaBtnClick in ADR_SetDatiController");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			dialogCreator.showAlertDialog("Errore",
					"Si è verificato un errore durante l'aggiornamento dei dati dell'ADR",
					"", Alert.AlertType.ERROR);
		}
	}
	
	@FXML
	private void annullaBtnClick(MouseEvent event)
	{
		Stage stage = (Stage) jb_annulla.getScene().getWindow();
		
		stage.close();
	}
	
	@FXML
	private void classeItemChange(ActionEvent event)
	{
		String sel_item = jcb_classe.getSelectionModel().getSelectedItem();
		
		if (sel_item == null || sel_item.isEmpty())
			jl_classe_descr.setText("");
		else
			for (ADR_Classi adr_c : adr_sing.getClassi())
				if (adr_c.getNumeroClasse().equals(sel_item))
				{
					jl_classe_descr.setText(adr_c.getDescrizione());
					
					return;
				}
	}
	
	@FXML
	private void trasportoItemChange(ActionEvent event)
	{
		String sel_item = jcb_trasporto.getSelectionModel().getSelectedItem();
		
		if (sel_item == null || sel_item.isEmpty())
			jl_trasporto_descr.setText("");
		else
			for (ADR_Trasporto adr_t : adr_sing.getTrasporti())
				if (Integer.toString(adr_t.getNumeroCategoria()).equals(sel_item))
				{
					jl_trasporto_descr.setText(adr_t.getDescrizione());
					
					return;
				}
	}
	
	@FXML
	private void imballagioItemChange(ActionEvent event)
	{
		String sel_item = jcb_imballaggio.getSelectionModel().getSelectedItem();
		
		if (sel_item == null || sel_item.isEmpty())
			jl_imballaggio_descr.setText("");
		else
			for (ADR_Imballaggio adr_i : adr_sing.getImballaggi())
				if (adr_i.getId().toString().equals(sel_item))
				{
					jl_imballaggio_descr.setText(adr_i.getDescrizione());
					
					return;
				}
	}
}