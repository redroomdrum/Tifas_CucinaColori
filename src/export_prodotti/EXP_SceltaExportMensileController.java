package export_prodotti;

import export_prodotti.beans.EXP_ExportType;
import export_prodotti.beans.EXP_ProdottoInfo;
import export_prodotti.generator.EXP_GiacExport;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

import javax.swing.*;
import java.net.URL;
import java.util.Calendar;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class EXP_SceltaExportMensileController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final Metodi met = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private TreeMap<String, EXP_ProdottoInfo> hm_dati = new TreeMap<>();
	private String s_file_dest = "";
	private String tipo = "";
	
	@FXML
	private ComboBox<String> jcb_tipo;
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private ComboBox<String> jcb_mese;
	@FXML
	private CheckBox jchek_all_year;
	@FXML
	private Button jb_crea_export;
	@FXML
	private Label jl_titolo;
	@FXML
	private Label jl_tipo;
	
	@Override
	public void initialize(URL url, ResourceBundle rb) { }
	
	public void initView(String s_tipo)
	{
		tipo = s_tipo;
		setAnni();
		initCBox();
		
		String s_export_qta = "Export quantità prodotti utilizzata";
		
		if (tipo.equals("Consumo"))
		{
			jl_titolo.setText(s_export_qta);
			jl_tipo.setVisible(true);
			jcb_tipo.setVisible(true);
		}
	}
	
	private void initCBox()
	{
		jcb_tipo.getItems().clear();
		jcb_mese.getItems().clear();
		
		jcb_tipo.getItems().add("Coloranti");
		jcb_tipo.getItems().add("Prodotti");
		jcb_tipo.getItems().add("Manutenzione");
		jcb_tipo.getItems().add("Coloranti e prodotti");
		jcb_tipo.getItems().add("Totale");
		
		jcb_mese.getItems().add("");
		
		for (int i = 1; i <= 12; i++)
			jcb_mese.getItems().add(Integer.toString(i));
	}
	
	private void setAnni()
	{
		Calendar cal = Calendar.getInstance();
		int anno_fine = cal.get(Calendar.YEAR);
		
		jcb_anno.getItems().add("");
		
		for (int i = 2016; i <= anno_fine; i++)
			jcb_anno.getItems().add(Integer.toString(i));
	}
	
	@FXML
	private void jCheckAllYearClick(MouseEvent event)
	{
		if (jchek_all_year.isSelected())
		{
			jcb_mese.getSelectionModel().select("");
			jcb_mese.setDisable(true);
		}
		else
			jcb_mese.setDisable(false);
	}
	
	@FXML
	private void creaExportBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			String s_tipo = jcb_tipo.getSelectionModel().getSelectedItem();
			boolean all_year = jchek_all_year.isSelected();
			int anno = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
			Calendar c = Calendar.getInstance();
			
			if (tipo.equals("Consumo"))
			{
				String data_start = "";
				String data_end = "";
				
				if (!all_year)
				{
					int mese = Integer.parseInt(jcb_mese.getSelectionModel().getSelectedItem());
					
					if (anno == c.get(Calendar.YEAR) && mese == (c.get(Calendar.MONTH) + 1))
					{
						loadingWindow.dispose();
						dialogCreator.showAlertDialog("Attenzione",
								"Non è possibile generare l'export dei consumi per il mese corrente",
								"", Alert.AlertType.WARNING);
						
						return;
					}
					
					String s_mese_start = "";
					String s_mese_end = "";
					
					if (mese>= 10)
						s_mese_start = Integer.toString(mese);
					else
						s_mese_start = "0" + mese;
					
					if (mese + 1 >= 10)
						s_mese_end = Integer.toString(mese + 1);
					else
						s_mese_end = "0" + (mese + 1);
					
					data_start = anno + "-" + s_mese_start + "-01";
					data_end = anno + "-" + s_mese_end + "-01";
				}
				else
				{
					data_start = anno + "-01-01";
					data_end = (anno + 1) + "-01-01";
				}
				
				if (s_tipo == null || s_tipo.isEmpty())
				{
					loadingWindow.dispose();
					dialogCreator.showAlertDialog("Attenzione",
							"Selezionare la tipologia di export da generare",
							"", Alert.AlertType.WARNING);
					
					return;
				}
				
				EXP_GiacExport exp_giacExport = new EXP_GiacExport(data_start, data_end, EXP_ExportType.CONSUMO_PRODOTTI, s_tipo);
				
				exp_giacExport.run();
				
				loadingWindow.dispose();
			}
		});
	}
}