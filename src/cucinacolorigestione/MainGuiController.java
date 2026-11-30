package cucinacolorigestione;

import export_prodotti.EXP_LottiProdotti;
import export_prodotti.EXP_SceltaExportController;
import export_prodotti.EXP_SceltaExportMensileController;
import export_prodotti.generator.EXP_ProdottiNonInUso;
import export_prodotti.generator.EXP_ProdottiUso;
import info_prod.InfoProdottiController;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Pair;
import jfx_table_row.ToDoOrdiniTRow;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import utils.CustomDialogCreator;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;

public class MainGuiController implements Initializable
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final Metodi met = new Metodi();
	private final UserSing userSing = UserSing.getInstance(false, "");
	private final NetLogger netLogger = NetLogger.getInstance();
	
	@FXML
	private Button jb_gestione_ordini;
	@FXML
	private Button jb_ins_arrivo;
	@FXML
	private Button jb_storico_arrivi;
	@FXML
	private Button jb_magazzino;
	@FXML
	private Button jb_pesata_ricetta;
	@FXML
	private Button jb_giac_mensile;
	@FXML
	private Button jb_documentazione;
	@FXML
	private Button jb_scarico_prod;
	@FXML
	private Button jb_info;
	@FXML
	private Button jb_report;
	@FXML
	private Button jb_ins_giac;
	@FXML
	private Button jb_premio;
	@FXML
	private Button jb_new_prod;
	@FXML
	private Button jb_reso_prod;
	@FXML
	private Button jb_fornitori;
	@FXML
	private Button jb_frasi_rischio;
	@FXML
	private Button jb_ordine_sciogliture;
	@FXML
	private Button jb_ZHDC;
	@FXML
	
	private AnchorPane paneLaboratorio;
	@FXML
	private Button jb_laboratorio;
	
	@FXML
	private TableView<ToDoOrdiniTRow> jt_todo_ordini;
	@FXML
	private TableColumn<ToDoOrdiniTRow, String> colCodice;
	@FXML
	private TableColumn<ToDoOrdiniTRow, String> colNome;
	@FXML
	private TableColumn<ToDoOrdiniTRow, String> colGiac;
	@FXML
	private TableColumn<ToDoOrdiniTRow, String> colScortaMin;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		
		setPermessiAccesso();
		setTableToDoOrdini();
		fillTableToDoOrdini();
		SwitchDB.getIstance().setDbSap("sap");
		Class c = MainGuiController.class;
		String p = c.getProtectionDomain().getCodeSource().getLocation().getPath();
		System.out.println("Path Assoluto: " + p);
		if(p.contains("elleaciti") || p.contains("Carrer")){
			paneLaboratorio.setVisible(true);
		}
	}
	
	private void setPermessiAccesso()
	{
		switch (userSing.getUtenteLoggato().getIdGruppo())
		{
			case 0:
				jb_gestione_ordini.setDisable(true);
				jb_ins_arrivo.setDisable(true);
				jb_storico_arrivi.setDisable(true);
				jb_magazzino.setDisable(true);
				jb_reso_prod.setDisable(true);
				jb_giac_mensile.setDisable(true);
				jb_documentazione.setDisable(true);
				jb_fornitori.setDisable(true);
				jb_pesata_ricetta.setDisable(true);
				jb_report.setDisable(true);
				jb_ins_giac.setDisable(true);
				jb_premio.setDisable(true);
				jb_new_prod.setDisable(true);
				jb_scarico_prod.setDisable(true);
				jb_frasi_rischio.setDisable(true);
				jb_ordine_sciogliture.setDisable(true);
				jb_ZHDC.setDisable(true);
				break;
			case 2:
				jb_ins_arrivo.setDisable(true);
				jb_storico_arrivi.setDisable(true);
				jb_magazzino.setDisable(true);
				jb_reso_prod.setDisable(true);
				jb_giac_mensile.setDisable(true);
				jb_documentazione.setDisable(true);
				jb_fornitori.setDisable(true);
				jb_pesata_ricetta.setDisable(true);
				jb_report.setDisable(true);
				jb_ins_giac.setDisable(true);
				jb_premio.setDisable(true);
				jb_new_prod.setDisable(true);
				jb_scarico_prod.setDisable(true);
				jb_frasi_rischio.setDisable(true);
				jb_ordine_sciogliture.setDisable(true);
				jb_ZHDC.setDisable(true);
				break;
			case 1:
				break;
			case 5:
				jb_giac_mensile.setDisable(true);
				jb_pesata_ricetta.setDisable(true);
				jb_ins_giac.setDisable(true);
				jb_new_prod.setDisable(true);
				jb_frasi_rischio.setDisable(true);
				jb_ordine_sciogliture.setDisable(true);
				jb_ZHDC.setDisable(true);
				break;
			case 3:
				jb_giac_mensile.setDisable(true);
				jb_pesata_ricetta.setDisable(true);
				jb_new_prod.setDisable(true);
				jb_ordine_sciogliture.setDisable(true);
				break;
			case 6:
				jb_ins_arrivo.setDisable(true);
				jb_giac_mensile.setDisable(true);
				jb_pesata_ricetta.setDisable(true);
				jb_ins_giac.setDisable(true);
				jb_premio.setDisable(true);
				jb_new_prod.setDisable(true);
				jb_ordine_sciogliture.setDisable(true);
				jb_ZHDC.setDisable(true);
				break;
			case 7:
				jb_giac_mensile.setDisable(true);
				jb_pesata_ricetta.setDisable(true);
				jb_ins_giac.setDisable(true);
				jb_ordine_sciogliture.setDisable(true);
				jb_ZHDC.setDisable(true);
				break;
			case 9:
				jb_giac_mensile.setDisable(true);
				jb_ins_giac.setDisable(true);
				jb_premio.setDisable(true);
				jb_new_prod.setDisable(true);
				jb_ZHDC.setDisable(true);
				break;
			default:
				break;
		}
		
		//jb_silos.setVisible(false);
		paneLaboratorio.setVisible(false);
	}
	
	@FXML
	private void gestioneOrdiniBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("Ordine.fxml"));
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
				netLogger.addLogString("Errore nel metodo gestioneOrdiniBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "Ordine.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	@FXML
	private void inserimentoArrivoBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ControlloDDT.fxml"));
				
				if (userSing.getUtenteLoggato().getIdGruppo() == 8 ||
						userSing.getUtenteLoggato().getIdGruppo() == 1 ||
						userSing.getUtenteLoggato().getIdGruppo() == 5 ||
						userSing.getUtenteLoggato().getIdGruppo() == 9)
					loader = new FXMLLoader(CucinaColoriGestione.class.getResource("InserimentoArrivi.fxml"));
				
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
				netLogger.addLogString("Errore nel metodo inserimentoArrivoBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ControlloDDT.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	@FXML
	private void storicoArriviBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("Arrivi.fxml"));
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
				netLogger.addLogString("Errore nel metodo storicoArriviBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "Arrivi.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	@FXML
	private void magazzinoBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("Magazzino.fxml"));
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
				netLogger.addLogString("Errore nel metodo magazzinoBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "Magazzino.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	@FXML
	private void pesaturaRicettaBtnClick(MouseEvent me)
	{
		//new ricetta_time(); //e.c.
		String uLog = userSing.getUtenteLoggato().getUsername();
		new ricetta_time_new(uLog);
	}
	
	@FXML
	private void giacMensileBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("GIAC_ShowData.fxml"));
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
				netLogger.addLogString("Errore nel metodo giacMensileBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "GIAC_ShowData.fxml");
				
				loadingWindow.dispose();
			}
		});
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
	private void scaricoProdottiBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ScaricoProdotto.fxml"));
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
				netLogger.addLogString("Errore nel metodo scaricoProdottiBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ScaricoProdotto.fxml");
				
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
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("InfoProdotti.fxml"));
				Parent root = loader.load();
				InfoProdottiController controller = loader.getController();
				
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
	private void reportBtnClick(MouseEvent me)
	{
		ArrayList<String> al_opz = new ArrayList<>();
		
		al_opz.add("");
		al_opz.add("Prodotti in uso");
		al_opz.add("Prodotti NON in uso");
		al_opz.add("Esistenza magazzino");
		al_opz.add("Esistenza magazzino - lotti");
		al_opz.add("Consumo");
		al_opz.add("Consumo per lotto");
		al_opz.add("Costo totale");
		
		if (userSing.getUtenteLoggato().getIdGruppo() == 3 ||
						userSing.getUtenteLoggato().getIdGruppo() == 4 ||
						userSing.getUtenteLoggato().getIdGruppo() == 7 ||
						userSing.getUtenteLoggato().getIdGruppo() == 6)
		{
			al_opz.add("Fatture arrivi");
			al_opz.add("Giacenza");
			al_opz.add("Giacenza - FISCALE"); //Enrico
		}
		
		String sel_opz = DialogCreator.showChoiceDialog("",
				"Esportazione dati",
				"Esporta il seguente report:",
				al_opz);
		
		if (sel_opz != null && !sel_opz.isEmpty())
		{
			switch (sel_opz)
			{
				case "Prodotti in uso":
					JFrame loadingUso = new LoadingWindow().getInitWindow();
					Platform.runLater(() ->
					{
						EXP_ProdottiUso exp_prodottiUso = new EXP_ProdottiUso();
						String file_uso = exp_prodottiUso.run();
						
						new OpenDocument(new File(file_uso));
						
						loadingUso.dispose();
					});
					break;

				case "Prodotti NON in uso":

					Pair<LocalDate,LocalDate> range =  CustomDialogCreator.showIntervalDatePicker("Seleziona il range di fine utilizzo", "Range");

					if (range == null)
						return;
					JFrame loadingNonUso = new LoadingWindow().getInitWindow();
					Platform.runLater(() ->
					{
						EXP_ProdottiNonInUso exp_prodottiUso = new EXP_ProdottiNonInUso();

						String file_uso = exp_prodottiUso.run(range.getKey(), range.getValue());

						new OpenDocument(new File(file_uso));

						loadingNonUso.dispose();
					});
					break;
				case "Esistenza magazzino":
					JFrame loadingWMag = new LoadingWindow().getInitWindow();
					Platform.runLater(() ->
					{
						EXP_LottiProdotti elp = new EXP_LottiProdotti();
						String file_lotti = elp.run(true);
						
						new OpenDocument(new File(file_lotti));
						
						loadingWMag.dispose();
					});
					break;
				case "Esistenza magazzino - lotti":
					JFrame loadingWepl = new LoadingWindow().getInitWindow();
					Platform.runLater(() ->
					{
						EXP_LottiProdotti elpl = new EXP_LottiProdotti();
						String file_epl = elpl.run(false);
						
						new OpenDocument(new File(file_epl));
						
						loadingWepl.dispose();
					});
					break;
				case "Consumo":
					try
					{
						FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("EXP_SceltaExportMensile.fxml"));
						Parent root = loader.load();
						EXP_SceltaExportMensileController controller = loader.getController();
						
						controller.initView(sel_opz);
						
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
						netLogger.addLogString("Errore nel metodo reportBtnClick in MainGuiController");
						netLogger.addExceptionLogString(LogType.IO_EXC, ex, "EXP_SceltaExportMensile.fxml");
					}
					break;
				case "Costo totale":
				case "Consumo per lotto":
					try
					{
						FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("EXP_SceltaExport.fxml"));
						Parent root = loader.load();
						EXP_SceltaExportController controller = loader.getController();
						
						controller.initView(sel_opz);
						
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
						netLogger.addLogString("Errore nel metodo reportBtnClick in MainGuiController");
						netLogger.addExceptionLogString(LogType.IO_EXC, ex, "EXP_SceltaExport.fxml");
					}
					break;
				case "Fatture arrivi":
					try
					{
						FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("EXP_ArriviFattureDDT.fxml"));
						Parent root = loader.load();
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
						netLogger.addLogString("Errore nel metodo reportBtnClick in MainGuiController");
						netLogger.addExceptionLogString(LogType.IO_EXC, ex, "EXP_ArriviFattureDDT.fxml");
					}
					break;
				case "Giacenza":
					try
					{
						FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("EXP_Giacenze.fxml"));
						Parent root = loader.load();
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
						netLogger.addLogString("Errore nel metodo reportBtnClick in MainGuiController");
						netLogger.addExceptionLogString(LogType.IO_EXC, ex, "EXP_Giacenze.fxml");
					}
					break;
				case "Giacenza - FISCALE":
					try
					{
						FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("EXP_GiacenzeFiscale.fxml"));
						Parent root = loader.load();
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
						netLogger.addLogString("Errore nel metodo reportBtnClick in MainGuiController");
						netLogger.addExceptionLogString(LogType.IO_EXC, ex, "EXP_GiacenzeFiscale.fxml");
					}
					break;
				default:
					break;
			}
		}
	}
	
	@FXML
	private void inserimentoGiacenzaBtnClick(MouseEvent me)
	{
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("PPG_ShowDataTable.fxml"));
			Parent root = loader.load();
			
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
			netLogger.addLogString("Errore nel metodo inserimentoGiacenzaBtnClick in MainGuiController");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "PPG_ShowDataTable.fxml");
		}
	}
	
	@FXML
	private void premioBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("PPG_ShowDataTablePremio.fxml"));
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
				netLogger.addLogString("Errore nel metodo premioBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "PPG_ShowDataTablePremio.fxml");
				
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
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("NuovoProdotto.fxml"));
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
	private void resoProdBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ResoProdotto.fxml"));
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
				netLogger.addLogString("Errore nel metodo resoProdBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ResoProdotto.fxml");
				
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
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("AnagraficaFornitori.fxml"));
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
	
	private void setTableToDoOrdini()
	{
		jt_todo_ordini.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jt_todo_ordini.getItems().clear();
		
		colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colGiac.setCellValueFactory(new PropertyValueFactory<>("giac"));
		colScortaMin.setCellValueFactory(new PropertyValueFactory<>("scortaMin"));
	}
	
	private void fillTableToDoOrdini()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String s_sql_giacenza = "SELECT codice_prodotto, SUM(numero_lotti) AS giac "
					+ "FROM prodotti_magazzino "
					+ "GROUP BY codice_prodotto "
					+ "ORDER BY codice_prodotto";
			String s_sql_scorta_min = "SELECT codice, nome, (scorta_min_calcolata + qta_ordine_std) AS min_scorta "
					+ "FROM archivio_prodotti "
					+ "WHERE uso = 't' "
					+ "AND tipo = 'colorante' "
					+ "AND stato_fisico = 'polvere' "
					+ "AND qta_ordine_std_manuale = 'f' "
					+ "AND (scorta_min_calcolata + qta_ordine_std) > 0 "
					+ "ORDER BY min_scorta DESC";
			
			Vector<String> v_par_giac = new Vector<>();
			
			v_par_giac.add("codice");
			v_par_giac.add("scatole");
			
			Vector<String> v_par_scorta_min = new Vector<>();
			
			v_par_scorta_min.add("codice");
			v_par_scorta_min.add("nome");
			v_par_scorta_min.add("scatole");
			
			Vector<Hashtable<String, String>> v_giac = con.getResult(s_sql_giacenza, v_par_giac);
			Vector<Hashtable<String, String>> v_scorta_min = con.getResult(s_sql_scorta_min, v_par_scorta_min);
			
			con.close();
			
			ArrayList<ToDoOrdiniTRow> al_data = new ArrayList<>();
			
			for (int j = 0; j < v_scorta_min.size(); j++)
			{
				Hashtable<String, String> ht_scorta_min = v_scorta_min.get(j);
				boolean b_check = false;
				
				int i_giac = 0;
				int i_scorta_min = 0;
				
				for (int i = 0; i < v_giac.size(); i++)
				{
					Hashtable<String, String> ht_giac = v_giac.get(i);
					
					if (ht_giac.get("codice").equals(ht_scorta_min.get("codice")))
					{
						ToDoOrdiniTRow toDoOrdiniTRow = new ToDoOrdiniTRow();
						
						b_check = true;
						
						try
						{
							String s_scorta_min = ht_scorta_min.get("scatole");
							double d_temp = Double.parseDouble(s_scorta_min.replace(",", "."));
							
							i_scorta_min = met.approssimaIntero(d_temp / 25d, 1);
						}
						catch (java.lang.ClassCastException ignored) { }
						
						try
						{
							String s_giac = ht_giac.get("scatole");
							i_giac = Integer.parseInt(s_giac);
						}
						catch (java.lang.ClassCastException ignored) { }
						
						if (i_giac < i_scorta_min)
						{
							toDoOrdiniTRow.setCodice(ht_scorta_min.get("codice"));
							toDoOrdiniTRow.setNome(ht_scorta_min.get("nome"));
							toDoOrdiniTRow.setGiac(Integer.toString(i_giac));
							toDoOrdiniTRow.setScortaMin(Integer.toString(i_scorta_min));
							
							al_data.add(toDoOrdiniTRow);
						}
						
						break;
					}
				}
				
				if (!b_check)
				{
					try
					{
						String s_scorta_min = ht_scorta_min.get("scatole");
						double d_temp = Double.parseDouble(s_scorta_min.replace(",", "."));
						
						i_scorta_min = met.approssimaIntero(d_temp / 25d, 1);
					}
					catch (java.lang.ClassCastException ignored) { }
					
					if (i_scorta_min > 0)
					{
						ToDoOrdiniTRow toDoOrdiniTRow = new ToDoOrdiniTRow();
						
						toDoOrdiniTRow.setCodice(ht_scorta_min.get("codice"));
						toDoOrdiniTRow.setNome(ht_scorta_min.get("nome"));
						toDoOrdiniTRow.setGiac(Integer.toString(i_giac));
						toDoOrdiniTRow.setScortaMin(Integer.toString(i_scorta_min));
						
						al_data.add(toDoOrdiniTRow);
					}
				}
			}
			
			ObservableList<ToDoOrdiniTRow> data = FXCollections.observableList(al_data);
			
			jt_todo_ordini.setItems(data);
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo fillTableToDoOrdini in MainGuiController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, "");
		}
	}
	
	@FXML
	private void ordineBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("TINT_OrdinaTintura.fxml"));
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
				netLogger.addLogString("Errore nel metodo silosBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "TINT_OrdinaTintura.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	@FXML
	private void zdhcBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ZDHC_Prodotti.fxml"));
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
				netLogger.addLogString("Errore nel metodo gestioneOrdiniBtnClick in MainGuiController");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "ZDHC_Prodotti.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
	
	@FXML
	private void laboratorioBtnClick(MouseEvent event)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			try
			{
				FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("LAB_MainGui.fxml"));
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
				netLogger.addLogString("Errore nel metodo laboratorioBtnClick in LAB_MainGui");
				netLogger.addExceptionLogString(LogType.IO_EXC, ex, "LAB_MainGui.fxml");
				
				loadingWindow.dispose();
			}
		});
	}
}
