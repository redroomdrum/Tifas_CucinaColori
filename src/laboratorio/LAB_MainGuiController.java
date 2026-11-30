package laboratorio;

import cucinacolorigestione.CucinaColoriGestione;
import info_prod.InfoProdottiController;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.LoadingWindow;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import javax.swing.*;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LAB_MainGuiController implements Initializable
{
	private final UserSing userSing = UserSing.getInstance(false, "");
	private final NetLogger netLogger = NetLogger.getInstance();

	@FXML
	private Button jb_documentazione;
	@FXML
	private Button jb_new_prod;
	@FXML
	private Button jb_fornitori;
	@FXML
	private Button jb_frasi_rischio;
	
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		setPermessiAccesso();
		SwitchDB.getIstance().setDbSap("sap");
	}
	
	private void setPermessiAccesso()
	{
		String uLog = userSing.getUtenteLoggato().getUsername();
		//System.out.println("Lo user name è: " + uLog);
		switch (userSing.getUtenteLoggato().getIdGruppo())
		{
			case 0:
				jb_fornitori.setDisable(true);
				jb_new_prod.setDisable(true);
				break;
			case 2:
				jb_fornitori.setDisable(true);
				jb_new_prod.setDisable(true);
				break;
			case 1:
				jb_fornitori.setDisable(true);
				jb_new_prod.setDisable(true);
			case 5:
				jb_new_prod.setDisable(true);
				jb_fornitori.setDisable(true);
				break;
			case 3:
				jb_new_prod.setDisable(true);
				jb_fornitori.setDisable(true);
				break;
			case 6:
				jb_new_prod.setDisable(true);
				jb_fornitori.setDisable(true);
				break;
			case 7:
				break;
			case 9:
				jb_new_prod.setDisable(true);
				jb_fornitori.setDisable(true);
				break;
			default:
				break;
		}
		
		LAB_UtenteSing sing = LAB_UtenteSing.getInstance(true,uLog);
		if(sing.isResponsabile()){
			jb_new_prod.setDisable(false);
			jb_fornitori.setDisable(false);
		}
		
	}
	
	
	@FXML
	private void documentazioneBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("DocumentiProdotti.fxml"));
				Parent root = loader.load();
				
				Scene scene = new Scene(root);
				Stage stage_new = new Stage();
				
				stage_new.setScene(scene);
				stage_new.setResizable(false);
				stage_new.centerOnScreen();
				stage_new.show();
				
				loadingWindow.dispose();
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo documentazioneBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "DocumentiProdotti.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	
	
	@FXML
	private void infoBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("LAB_InfoProdotti.fxml"));
				Parent root = loader.load();
				LAB_InfoProdottiController controller = loader.getController();
				
				controller.initView(null, null, null);
				
				Scene scene = new Scene(root);
				Stage stage_new = new Stage();
				
				stage_new.setScene(scene);
				stage_new.setResizable(false);
				stage_new.centerOnScreen();
				stage_new.show();
				
				loadingWindow.dispose();
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo infoBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "InfoProdotti.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	
	@FXML
	private void nuovoProdottoBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("LAB_NuovoProdotto.fxml"));
				Parent root = loader.load();
				
				Scene scene = new Scene(root);
				Stage stage_new = new Stage();
				
				stage_new.setScene(scene);
				stage_new.setResizable(false);
				stage_new.centerOnScreen();
				stage_new.show();
				
				loadingWindow.dispose();
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo nuovoProdottoBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "NuovoProdotto.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	
	
	@FXML
	private void fornitoriBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("LAB_AnagraficaFornitori.fxml"));
				Parent root = loader.load();
				
				Scene scene = new Scene(root);
				Stage stage_new = new Stage();
				
				stage_new.setScene(scene);
				stage_new.setResizable(false);
				stage_new.centerOnScreen();
				stage_new.show();
				
				loadingWindow.dispose();
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo fornitoriBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "AnagraficaFornitori.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	@FXML
	private void frasiRischioBtnClick(MouseEvent mouseEvent)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("FR_Gestione.fxml"));
				Parent root = loader.load();
				
				Scene scene = new Scene(root);
				Stage stage_new = new Stage();
				
				stage_new.setScene(scene);
				stage_new.setResizable(false);
				stage_new.centerOnScreen();
				stage_new.show();
				
				loadingWindow.dispose();
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
				netLogger.addLogString("Errore nel metodo frasiRischioBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "FR_Gestione.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
}
