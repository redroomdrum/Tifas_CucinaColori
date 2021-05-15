package export_prodotti;

import export_prodotti.beans.EXP_ExportType;
import export_prodotti.beans.EXP_ProdottoInfo;
import export_prodotti.generator.EXP_GiacExport;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

import javax.swing.*;
import java.net.URL;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class EXP_SceltaExportController implements Initializable
{
	private final DialogCreator dialogCreator = DialogCreator.getInstance();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final Metodi met = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private TreeMap<String, EXP_ProdottoInfo> hm_dati = new TreeMap<>();
	private String s_file_dest = "";
	private String tipo = "";
	
	@FXML
	private DatePicker jdc_data_inizio;
	@FXML
	private DatePicker jdc_data_fine;
	@FXML
	private ComboBox<String> jcb_tipo;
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
		initCBox();
		
		String s_export_qta = "Export quantità prodotti utilizzata";
		String s_export_qta_lotto = "Export quantità prodotti utilizzata per lotti";
		String s_export_costo = "Export totale costo coloranti (classi tintoriali)";
		
		switch (tipo)
		{
			case "Costo totale":
				jl_titolo.setText(s_export_costo);
				jl_tipo.setVisible(false);
				jcb_tipo.setVisible(false);
				setDate();
				break;
			case "Consumo per lotto":
				jl_titolo.setText(s_export_qta_lotto);
				jl_tipo.setVisible(true);
				jcb_tipo.setVisible(true);
				setDateGiornaliere();
				break;
			default:
				break;
		}
	}
	
	private void initCBox()
	{
		jcb_tipo.getItems().clear();
		jcb_tipo.getItems().add("Coloranti");
		jcb_tipo.getItems().add("Prodotti");
		jcb_tipo.getItems().add("Coloranti e prodotti");
	}
	
	private void setDate()
	{
		Calendar cal = Calendar.getInstance();
		
		cal.set(Calendar.MONTH, cal.get(Calendar.MONTH) - 1);
		cal.set(Calendar.DAY_OF_MONTH, 1);
		
		jdc_data_inizio.setValue(cal.getTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
		
		cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
		
		jdc_data_fine.setValue(cal.getTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
	}
	
	private void setDateGiornaliere()
	{
		jdc_data_inizio.setValue(LocalDate.now());
		jdc_data_fine.setValue(LocalDate.now());
	}
	
	@FXML
	private void creaExportBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			hm_dati = new TreeMap<>();
			
			if (jdc_data_inizio.getValue() == null || jdc_data_fine.getValue() == null)
			{
				loadingWindow.dispose();
				dialogCreator.showAlertDialog("Attenzione",
						"Date mancanti",
						"Inserire sia la data di inizio sia la data di fine",
						Alert.AlertType.WARNING);
				
				return;
			}
			
			LocalDate d_start = jdc_data_inizio.getValue();
			LocalDate d_end = jdc_data_fine.getValue();
			
			if (d_start.isAfter(d_end))
			{
				loadingWindow.dispose();
				dialogCreator.showAlertDialog("Attenzione",
						"La data di fine non può essere precedente alla data di inizio",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			String s_data_inizio = dateFunction.localDate2String(d_start, "yyyy-MM-dd");
			String s_data_fine = dateFunction.localDate2String(d_end, "yyyy-MM-dd");
			String s_tipo = jcb_tipo.getSelectionModel().getSelectedItem();
			
			switch (tipo)
			{
				case "Costo totale":
					EXP_CostoColoranti cc = new EXP_CostoColoranti(s_data_inizio, s_data_fine);
					
					cc.run();
					break;
				case "Consumo per lotto":
					EXP_GiacExport exp_giacExport = new EXP_GiacExport(s_data_inizio, s_data_fine, EXP_ExportType.CONSUMO_PRODOTTI_LOTTO, s_tipo);
					
					exp_giacExport.run();
					break;
				default:
					break;
			}
			
			loadingWindow.dispose();
		});
	}
}