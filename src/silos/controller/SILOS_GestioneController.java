package silos.controller;

import cucinacolorigestione.CucinaColoriGestione;
import info_prod.InfoProdottiController;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import metodiFX.utils.DialogCreator;
import network.NetLogger;
import network.beans.LogType;
import scarico_prodotti.ScaricoProdottoController;
import silos.beans.SILOS_ProdData;
import silos.beans.SILOS_TableRow;
import silos.beans.SILOS_ViewData;
import silos.query.SILOS_GestioneQ;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.ArrayList;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class SILOS_GestioneController implements Initializable
{
	private final TreeMap<Integer, SILOS_ViewData> tm_silos2viewData = new TreeMap<>();
	private ArrayList<SILOS_ProdData> al_silos_prod = null;
	
	//region FXML definition
	@FXML
	private ImageView imgSilos_L1;
	@FXML
	private ImageView imgSilos_L2;
	@FXML
	private ImageView imgSilos_L3;
	@FXML
	private ImageView imgSilos_U1;
	@FXML
	private ImageView imgSilos_U2;
	@FXML
	private Circle cs_L1_41;
	@FXML
	private Circle cs_L1_42;
	@FXML
	private Circle cs_L1_43;
	@FXML
	private Circle cs_L1_44;
	@FXML
	private Circle cs_L1_45;
	@FXML
	private Circle cs_L1_46;
	@FXML
	private Circle cs_L1_47;
	@FXML
	private Circle cs_L1_48;
	@FXML
	private Circle cs_L1_49;
	@FXML
	private Circle cs_L1_50;
	@FXML
	private Circle cs_L1_51;
	@FXML
	private Circle cs_L1_52;
	@FXML
	private Circle cs_L1_53;
	@FXML
	private Circle cs_L1_54;
	@FXML
	private Circle cs_L1_55;
	@FXML
	private Circle cs_L1_56;
	@FXML
	private Circle cs_L1_57;
	@FXML
	private Circle cs_L1_58;
	@FXML
	private Circle cs_L1_59;
	@FXML
	private Circle cs_L1_60;
	@FXML
	private Circle cs_L2_21;
	@FXML
	private Circle cs_L2_22;
	@FXML
	private Circle cs_L2_23;
	@FXML
	private Circle cs_L2_24;
	@FXML
	private Circle cs_L2_25;
	@FXML
	private Circle cs_L2_26;
	@FXML
	private Circle cs_L2_27;
	@FXML
	private Circle cs_L2_28;
	@FXML
	private Circle cs_L2_29;
	@FXML
	private Circle cs_L2_30;
	@FXML
	private Circle cs_L2_31;
	@FXML
	private Circle cs_L2_32;
	@FXML
	private Circle cs_L2_33;
	@FXML
	private Circle cs_L2_34;
	@FXML
	private Circle cs_L2_35;
	@FXML
	private Circle cs_L2_36;
	@FXML
	private Circle cs_L2_37;
	@FXML
	private Circle cs_L2_38;
	@FXML
	private Circle cs_L2_39;
	@FXML
	private Circle cs_L2_40;
	@FXML
	private Circle cs_L3_1;
	@FXML
	private Circle cs_L3_2;
	@FXML
	private Circle cs_L3_3;
	@FXML
	private Circle cs_L3_4;
	@FXML
	private Circle cs_L3_5;
	@FXML
	private Circle cs_L3_6;
	@FXML
	private Circle cs_L3_7;
	@FXML
	private Circle cs_L3_8;
	@FXML
	private Circle cs_L3_9;
	@FXML
	private Circle cs_L3_10;
	@FXML
	private Circle cs_L3_11;
	@FXML
	private Circle cs_L3_12;
	@FXML
	private Circle cs_L3_13;
	@FXML
	private Circle cs_L3_14;
	@FXML
	private Circle cs_L3_15;
	@FXML
	private Circle cs_L3_16;
	@FXML
	private Circle cs_L3_17;
	@FXML
	private Circle cs_L3_18;
	@FXML
	private Circle cs_L3_19;
	@FXML
	private Circle cs_L3_20;
	@FXML
	private Circle cs_U1_61;
	@FXML
	private Circle cs_U1_62;
	@FXML
	private Circle cs_U1_63;
	@FXML
	private Circle cs_U1_64;
	@FXML
	private Circle cs_U1_65;
	@FXML
	private Circle cs_U1_66;
	@FXML
	private Circle cs_U1_67;
	@FXML
	private Circle cs_U1_68;
	@FXML
	private Circle cs_U1_69;
	@FXML
	private Circle cs_U1_70;
	@FXML
	private Circle cs_U1_71;
	@FXML
	private Circle cs_U1_72;
	@FXML
	private Circle cs_U1_73;
	@FXML
	private Circle cs_U1_74;
	@FXML
	private Circle cs_U1_75;
	@FXML
	private Circle cs_U1_76;
	@FXML
	private Circle cs_U1_77;
	@FXML
	private Circle cs_U1_78;
	@FXML
	private Circle cs_U1_79;
	@FXML
	private Circle cs_U1_80;
	@FXML
	private Circle cs_U1_81;
	@FXML
	private Circle cs_U1_82;
	@FXML
	private Circle cs_U1_83;
	@FXML
	private Circle cs_U1_84;
	@FXML
	private Circle cs_U1_85;
	@FXML
	private Circle cs_U1_86;
	@FXML
	private Circle cs_U1_87;
	@FXML
	private Circle cs_U1_88;
	@FXML
	private Circle cs_U1_89;
	@FXML
	private Circle cs_U1_90;
	@FXML
	private Circle cs_U2_91;
	@FXML
	private Circle cs_U2_92;
	@FXML
	private Circle cs_U2_93;
	@FXML
	private Circle cs_U2_94;
	@FXML
	private Circle cs_U2_95;
	@FXML
	private Circle cs_U2_96;
	@FXML
	private Circle cs_U2_97;
	@FXML
	private Circle cs_U2_98;
	@FXML
	private Circle cs_U2_99;
	@FXML
	private Circle cs_U2_100;
	@FXML
	private Circle cs_U2_101;
	@FXML
	private Circle cs_U2_102;
	@FXML
	private Circle cs_U2_103;
	@FXML
	private Circle cs_U2_104;
	@FXML
	private Circle cs_U2_105;
	@FXML
	private Circle cs_U2_106;
	@FXML
	private Circle cs_U2_107;
	@FXML
	private Circle cs_U2_108;
	@FXML
	private Circle cs_U2_109;
	@FXML
	private Circle cs_U2_110;
	@FXML
	private Circle cs_U2_111;
	@FXML
	private Circle cs_U2_112;
	@FXML
	private Circle cs_U2_113;
	@FXML
	private Circle cs_U2_114;
	@FXML
	private Circle cs_U2_115;
	@FXML
	private Circle cs_U2_116;
	@FXML
	private Circle cs_U2_117;
	@FXML
	private Circle cs_U2_118;
	@FXML
	private Circle cs_U2_119;
	@FXML
	private Circle cs_U2_120;
	@FXML
	private Label lbl_L3_silos_1;
	@FXML
	private Label lbl_L3_silos_2;
	@FXML
	private Label lbl_L3_silos_3;
	@FXML
	private Label lbl_L3_silos_4;
	@FXML
	private Label lbl_L3_silos_5;
	@FXML
	private Label lbl_L3_silos_6;
	@FXML
	private Label lbl_L3_silos_7;
	@FXML
	private Label lbl_L3_silos_8;
	@FXML
	private Label lbl_L3_silos_9;
	@FXML
	private Label lbl_L3_silos_10;
	@FXML
	private Label lbl_L3_silos_11;
	@FXML
	private Label lbl_L3_silos_12;
	@FXML
	private Label lbl_L3_silos_13;
	@FXML
	private Label lbl_L3_silos_14;
	@FXML
	private Label lbl_L3_silos_15;
	@FXML
	private Label lbl_L3_silos_16;
	@FXML
	private Label lbl_L3_silos_17;
	@FXML
	private Label lbl_L3_silos_18;
	@FXML
	private Label lbl_L3_silos_19;
	@FXML
	private Label lbl_L3_silos_20;
	@FXML
	private Label lbl_L2_silos_21;
	@FXML
	private Label lbl_L2_silos_22;
	@FXML
	private Label lbl_L2_silos_23;
	@FXML
	private Label lbl_L2_silos_24;
	@FXML
	private Label lbl_L2_silos_25;
	@FXML
	private Label lbl_L2_silos_26;
	@FXML
	private Label lbl_L2_silos_27;
	@FXML
	private Label lbl_L2_silos_28;
	@FXML
	private Label lbl_L2_silos_29;
	@FXML
	private Label lbl_L2_silos_30;
	@FXML
	private Label lbl_L2_silos_31;
	@FXML
	private Label lbl_L2_silos_32;
	@FXML
	private Label lbl_L2_silos_33;
	@FXML
	private Label lbl_L2_silos_34;
	@FXML
	private Label lbl_L2_silos_35;
	@FXML
	private Label lbl_L2_silos_36;
	@FXML
	private Label lbl_L2_silos_37;
	@FXML
	private Label lbl_L2_silos_38;
	@FXML
	private Label lbl_L2_silos_39;
	@FXML
	private Label lbl_L2_silos_40;
	@FXML
	private Label lbl_L1_silos_41;
	@FXML
	private Label lbl_L1_silos_42;
	@FXML
	private Label lbl_L1_silos_43;
	@FXML
	private Label lbl_L1_silos_44;
	@FXML
	private Label lbl_L1_silos_45;
	@FXML
	private Label lbl_L1_silos_46;
	@FXML
	private Label lbl_L1_silos_47;
	@FXML
	private Label lbl_L1_silos_48;
	@FXML
	private Label lbl_L1_silos_49;
	@FXML
	private Label lbl_L1_silos_50;
	@FXML
	private Label lbl_L1_silos_51;
	@FXML
	private Label lbl_L1_silos_52;
	@FXML
	private Label lbl_L1_silos_53;
	@FXML
	private Label lbl_L1_silos_54;
	@FXML
	private Label lbl_L1_silos_55;
	@FXML
	private Label lbl_L1_silos_56;
	@FXML
	private Label lbl_L1_silos_57;
	@FXML
	private Label lbl_L1_silos_58;
	@FXML
	private Label lbl_L1_silos_59;
	@FXML
	private Label lbl_L1_silos_60;
	@FXML
	private Label lbl_U1_silos_61;
	@FXML
	private Label lbl_U1_silos_62;
	@FXML
	private Label lbl_U1_silos_63;
	@FXML
	private Label lbl_U1_silos_64;
	@FXML
	private Label lbl_U1_silos_65;
	@FXML
	private Label lbl_U1_silos_66;
	@FXML
	private Label lbl_U1_silos_67;
	@FXML
	private Label lbl_U1_silos_68;
	@FXML
	private Label lbl_U1_silos_69;
	@FXML
	private Label lbl_U1_silos_70;
	@FXML
	private Label lbl_U1_silos_71;
	@FXML
	private Label lbl_U1_silos_72;
	@FXML
	private Label lbl_U1_silos_73;
	@FXML
	private Label lbl_U1_silos_74;
	@FXML
	private Label lbl_U1_silos_75;
	@FXML
	private Label lbl_U1_silos_76;
	@FXML
	private Label lbl_U1_silos_77;
	@FXML
	private Label lbl_U1_silos_78;
	@FXML
	private Label lbl_U1_silos_79;
	@FXML
	private Label lbl_U1_silos_80;
	@FXML
	private Label lbl_U1_silos_81;
	@FXML
	private Label lbl_U1_silos_82;
	@FXML
	private Label lbl_U1_silos_83;
	@FXML
	private Label lbl_U1_silos_84;
	@FXML
	private Label lbl_U1_silos_85;
	@FXML
	private Label lbl_U1_silos_86;
	@FXML
	private Label lbl_U1_silos_87;
	@FXML
	private Label lbl_U1_silos_88;
	@FXML
	private Label lbl_U1_silos_89;
	@FXML
	private Label lbl_U1_silos_90;
	@FXML
	private Label lbl_U2_silos_91;
	@FXML
	private Label lbl_U2_silos_92;
	@FXML
	private Label lbl_U2_silos_93;
	@FXML
	private Label lbl_U2_silos_94;
	@FXML
	private Label lbl_U2_silos_95;
	@FXML
	private Label lbl_U2_silos_96;
	@FXML
	private Label lbl_U2_silos_97;
	@FXML
	private Label lbl_U2_silos_98;
	@FXML
	private Label lbl_U2_silos_99;
	@FXML
	private Label lbl_U2_silos_100;
	@FXML
	private Label lbl_U2_silos_101;
	@FXML
	private Label lbl_U2_silos_102;
	@FXML
	private Label lbl_U2_silos_103;
	@FXML
	private Label lbl_U2_silos_104;
	@FXML
	private Label lbl_U2_silos_105;
	@FXML
	private Label lbl_U2_silos_106;
	@FXML
	private Label lbl_U2_silos_107;
	@FXML
	private Label lbl_U2_silos_108;
	@FXML
	private Label lbl_U2_silos_109;
	@FXML
	private Label lbl_U2_silos_110;
	@FXML
	private Label lbl_U2_silos_111;
	@FXML
	private Label lbl_U2_silos_112;
	@FXML
	private Label lbl_U2_silos_113;
	@FXML
	private Label lbl_U2_silos_114;
	@FXML
	private Label lbl_U2_silos_115;
	@FXML
	private Label lbl_U2_silos_116;
	@FXML
	private Label lbl_U2_silos_117;
	@FXML
	private Label lbl_U2_silos_118;
	@FXML
	private Label lbl_U2_silos_119;
	@FXML
	private Label lbl_U2_silos_120;
	@FXML
	private TableView<SILOS_TableRow> jtSilosData;
	@FXML
	private TableColumn<SILOS_TableRow, String> colIdSilos;
	@FXML
	private TableColumn<SILOS_TableRow, String> colCodiceProd;
	@FXML
	private TableColumn<SILOS_TableRow, String> colNomeProd;
	@FXML
	private Button jbEditColorante;
	@FXML
	private Button jbRemoveColorante;
	//endregion
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		initData();
	}
	
	private void initData()
	{
		initTmAssoc();
		al_silos_prod = SILOS_GestioneQ.getDatiSilos();
		setToolTipSilos();
		initTableSilos();
		fillTableSilos(al_silos_prod);
		
		jbEditColorante.setDisable(true);
		jbRemoveColorante.setDisable(true);
		
		for (SILOS_ViewData viewData : tm_silos2viewData.values())
		{
			viewData.getSilos().setStroke(Paint.valueOf("0x000000ff")); //colore nero
			viewData.getSilos().setStrokeWidth(1d);
		}
	}
	
	private SILOS_ProdData getProdottoBySilos(int silos)
	{
		for (SILOS_ProdData data : al_silos_prod)
			if (data.getIdSilos() == silos)
				return data;
			
		return null;
	}
	
	private void initTmAssoc()
	{
		tm_silos2viewData.put(1, composeSilosData(cs_L3_1, imgSilos_L3, lbl_L3_silos_1));
		tm_silos2viewData.put(2, composeSilosData(cs_L3_2, imgSilos_L3, lbl_L3_silos_2));
		tm_silos2viewData.put(3, composeSilosData(cs_L3_3, imgSilos_L3, lbl_L3_silos_3));
		tm_silos2viewData.put(4, composeSilosData(cs_L3_4, imgSilos_L3, lbl_L3_silos_4));
		tm_silos2viewData.put(5, composeSilosData(cs_L3_5, imgSilos_L3, lbl_L3_silos_5));
		tm_silos2viewData.put(6, composeSilosData(cs_L3_6, imgSilos_L3, lbl_L3_silos_6));
		tm_silos2viewData.put(7, composeSilosData(cs_L3_7, imgSilos_L3, lbl_L3_silos_7));
		tm_silos2viewData.put(8, composeSilosData(cs_L3_8, imgSilos_L3, lbl_L3_silos_8));
		tm_silos2viewData.put(9, composeSilosData(cs_L3_9, imgSilos_L3, lbl_L3_silos_9));
		tm_silos2viewData.put(10, composeSilosData(cs_L3_10, imgSilos_L3, lbl_L3_silos_10));
		tm_silos2viewData.put(11, composeSilosData(cs_L3_11, imgSilos_L3, lbl_L3_silos_11));
		tm_silos2viewData.put(12, composeSilosData(cs_L3_12, imgSilos_L3, lbl_L3_silos_12));
		tm_silos2viewData.put(13, composeSilosData(cs_L3_13, imgSilos_L3, lbl_L3_silos_13));
		tm_silos2viewData.put(14, composeSilosData(cs_L3_14, imgSilos_L3, lbl_L3_silos_14));
		tm_silos2viewData.put(15, composeSilosData(cs_L3_15, imgSilos_L3, lbl_L3_silos_15));
		tm_silos2viewData.put(16, composeSilosData(cs_L3_16, imgSilos_L3, lbl_L3_silos_16));
		tm_silos2viewData.put(17, composeSilosData(cs_L3_17, imgSilos_L3, lbl_L3_silos_17));
		tm_silos2viewData.put(18, composeSilosData(cs_L3_18, imgSilos_L3, lbl_L3_silos_18));
		tm_silos2viewData.put(19, composeSilosData(cs_L3_19, imgSilos_L3, lbl_L3_silos_19));
		tm_silos2viewData.put(20, composeSilosData(cs_L3_20, imgSilos_L3, lbl_L3_silos_20));
		tm_silos2viewData.put(21, composeSilosData(cs_L2_21, imgSilos_L2, lbl_L2_silos_21));
		tm_silos2viewData.put(22, composeSilosData(cs_L2_22, imgSilos_L2, lbl_L2_silos_22));
		tm_silos2viewData.put(23, composeSilosData(cs_L2_23, imgSilos_L2, lbl_L2_silos_23));
		tm_silos2viewData.put(24, composeSilosData(cs_L2_24, imgSilos_L2, lbl_L2_silos_24));
		tm_silos2viewData.put(25, composeSilosData(cs_L2_25, imgSilos_L2, lbl_L2_silos_25));
		tm_silos2viewData.put(26, composeSilosData(cs_L2_26, imgSilos_L2, lbl_L2_silos_26));
		tm_silos2viewData.put(27, composeSilosData(cs_L2_27, imgSilos_L2, lbl_L2_silos_27));
		tm_silos2viewData.put(28, composeSilosData(cs_L2_28, imgSilos_L2, lbl_L2_silos_28));
		tm_silos2viewData.put(29, composeSilosData(cs_L2_29, imgSilos_L2, lbl_L2_silos_29));
		tm_silos2viewData.put(30, composeSilosData(cs_L2_30, imgSilos_L2, lbl_L2_silos_30));
		tm_silos2viewData.put(31, composeSilosData(cs_L2_31, imgSilos_L2, lbl_L2_silos_31));
		tm_silos2viewData.put(32, composeSilosData(cs_L2_32, imgSilos_L2, lbl_L2_silos_32));
		tm_silos2viewData.put(33, composeSilosData(cs_L2_33, imgSilos_L2, lbl_L2_silos_33));
		tm_silos2viewData.put(34, composeSilosData(cs_L2_34, imgSilos_L2, lbl_L2_silos_34));
		tm_silos2viewData.put(35, composeSilosData(cs_L2_35, imgSilos_L2, lbl_L2_silos_35));
		tm_silos2viewData.put(36, composeSilosData(cs_L2_36, imgSilos_L2, lbl_L2_silos_36));
		tm_silos2viewData.put(37, composeSilosData(cs_L2_37, imgSilos_L2, lbl_L2_silos_37));
		tm_silos2viewData.put(38, composeSilosData(cs_L2_38, imgSilos_L2, lbl_L2_silos_38));
		tm_silos2viewData.put(39, composeSilosData(cs_L2_39, imgSilos_L2, lbl_L2_silos_39));
		tm_silos2viewData.put(40, composeSilosData(cs_L2_40, imgSilos_L2, lbl_L2_silos_40));
		tm_silos2viewData.put(41, composeSilosData(cs_L1_41, imgSilos_L1, lbl_L1_silos_41));
		tm_silos2viewData.put(42, composeSilosData(cs_L1_42, imgSilos_L1, lbl_L1_silos_42));
		tm_silos2viewData.put(43, composeSilosData(cs_L1_43, imgSilos_L1, lbl_L1_silos_43));
		tm_silos2viewData.put(44, composeSilosData(cs_L1_44, imgSilos_L1, lbl_L1_silos_44));
		tm_silos2viewData.put(45, composeSilosData(cs_L1_45, imgSilos_L1, lbl_L1_silos_45));
		tm_silos2viewData.put(46, composeSilosData(cs_L1_46, imgSilos_L1, lbl_L1_silos_46));
		tm_silos2viewData.put(47, composeSilosData(cs_L1_47, imgSilos_L1, lbl_L1_silos_47));
		tm_silos2viewData.put(48, composeSilosData(cs_L1_48, imgSilos_L1, lbl_L1_silos_48));
		tm_silos2viewData.put(49, composeSilosData(cs_L1_49, imgSilos_L1, lbl_L1_silos_49));
		tm_silos2viewData.put(50, composeSilosData(cs_L1_50, imgSilos_L1, lbl_L1_silos_50));
		tm_silos2viewData.put(51, composeSilosData(cs_L1_51, imgSilos_L1, lbl_L1_silos_51));
		tm_silos2viewData.put(52, composeSilosData(cs_L1_52, imgSilos_L1, lbl_L1_silos_52));
		tm_silos2viewData.put(53, composeSilosData(cs_L1_53, imgSilos_L1, lbl_L1_silos_53));
		tm_silos2viewData.put(54, composeSilosData(cs_L1_54, imgSilos_L1, lbl_L1_silos_54));
		tm_silos2viewData.put(55, composeSilosData(cs_L1_55, imgSilos_L1, lbl_L1_silos_55));
		tm_silos2viewData.put(56, composeSilosData(cs_L1_56, imgSilos_L1, lbl_L1_silos_56));
		tm_silos2viewData.put(57, composeSilosData(cs_L1_57, imgSilos_L1, lbl_L1_silos_57));
		tm_silos2viewData.put(58, composeSilosData(cs_L1_58, imgSilos_L1, lbl_L1_silos_58));
		tm_silos2viewData.put(59, composeSilosData(cs_L1_59, imgSilos_L1, lbl_L1_silos_59));
		tm_silos2viewData.put(60, composeSilosData(cs_L1_60, imgSilos_L1, lbl_L1_silos_60));
		tm_silos2viewData.put(61, composeSilosData(cs_U1_61, imgSilos_U1, lbl_U1_silos_61));
		tm_silos2viewData.put(62, composeSilosData(cs_U1_62, imgSilos_U1, lbl_U1_silos_62));
		tm_silos2viewData.put(63, composeSilosData(cs_U1_63, imgSilos_U1, lbl_U1_silos_63));
		tm_silos2viewData.put(64, composeSilosData(cs_U1_64, imgSilos_U1, lbl_U1_silos_64));
		tm_silos2viewData.put(65, composeSilosData(cs_U1_65, imgSilos_U1, lbl_U1_silos_65));
		tm_silos2viewData.put(66, composeSilosData(cs_U1_66, imgSilos_U1, lbl_U1_silos_66));
		tm_silos2viewData.put(67, composeSilosData(cs_U1_67, imgSilos_U1, lbl_U1_silos_67));
		tm_silos2viewData.put(68, composeSilosData(cs_U1_68, imgSilos_U1, lbl_U1_silos_68));
		tm_silos2viewData.put(69, composeSilosData(cs_U1_69, imgSilos_U1, lbl_U1_silos_69));
		tm_silos2viewData.put(70, composeSilosData(cs_U1_70, imgSilos_U1, lbl_U1_silos_70));
		tm_silos2viewData.put(71, composeSilosData(cs_U1_71, imgSilos_U1, lbl_U1_silos_71));
		tm_silos2viewData.put(72, composeSilosData(cs_U1_72, imgSilos_U1, lbl_U1_silos_72));
		tm_silos2viewData.put(73, composeSilosData(cs_U1_73, imgSilos_U1, lbl_U1_silos_73));
		tm_silos2viewData.put(74, composeSilosData(cs_U1_74, imgSilos_U1, lbl_U1_silos_74));
		tm_silos2viewData.put(75, composeSilosData(cs_U1_75, imgSilos_U1, lbl_U1_silos_75));
		tm_silos2viewData.put(76, composeSilosData(cs_U1_76, imgSilos_U1, lbl_U1_silos_76));
		tm_silos2viewData.put(77, composeSilosData(cs_U1_77, imgSilos_U1, lbl_U1_silos_77));
		tm_silos2viewData.put(78, composeSilosData(cs_U1_78, imgSilos_U1, lbl_U1_silos_78));
		tm_silos2viewData.put(79, composeSilosData(cs_U1_79, imgSilos_U1, lbl_U1_silos_79));
		tm_silos2viewData.put(80, composeSilosData(cs_U1_80, imgSilos_U1, lbl_U1_silos_80));
		tm_silos2viewData.put(81, composeSilosData(cs_U1_81, imgSilos_U1, lbl_U1_silos_81));
		tm_silos2viewData.put(82, composeSilosData(cs_U1_82, imgSilos_U1, lbl_U1_silos_82));
		tm_silos2viewData.put(83, composeSilosData(cs_U1_83, imgSilos_U1, lbl_U1_silos_83));
		tm_silos2viewData.put(84, composeSilosData(cs_U1_84, imgSilos_U1, lbl_U1_silos_84));
		tm_silos2viewData.put(85, composeSilosData(cs_U1_85, imgSilos_U1, lbl_U1_silos_85));
		tm_silos2viewData.put(86, composeSilosData(cs_U1_86, imgSilos_U1, lbl_U1_silos_86));
		tm_silos2viewData.put(87, composeSilosData(cs_U1_87, imgSilos_U1, lbl_U1_silos_87));
		tm_silos2viewData.put(88, composeSilosData(cs_U1_88, imgSilos_U1, lbl_U1_silos_88));
		tm_silos2viewData.put(89, composeSilosData(cs_U1_89, imgSilos_U1, lbl_U1_silos_89));
		tm_silos2viewData.put(90, composeSilosData(cs_U1_90, imgSilos_U1, lbl_U1_silos_90));
		tm_silos2viewData.put(91, composeSilosData(cs_U2_91, imgSilos_U2, lbl_U2_silos_91));
		tm_silos2viewData.put(92, composeSilosData(cs_U2_92, imgSilos_U2, lbl_U2_silos_92));
		tm_silos2viewData.put(93, composeSilosData(cs_U2_93, imgSilos_U2, lbl_U2_silos_93));
		tm_silos2viewData.put(94, composeSilosData(cs_U2_94, imgSilos_U2, lbl_U2_silos_94));
		tm_silos2viewData.put(95, composeSilosData(cs_U2_95, imgSilos_U2, lbl_U2_silos_95));
		tm_silos2viewData.put(96, composeSilosData(cs_U2_96, imgSilos_U2, lbl_U2_silos_96));
		tm_silos2viewData.put(97, composeSilosData(cs_U2_97, imgSilos_U2, lbl_U2_silos_97));
		tm_silos2viewData.put(98, composeSilosData(cs_U2_98, imgSilos_U2, lbl_U2_silos_98));
		tm_silos2viewData.put(99, composeSilosData(cs_U2_99, imgSilos_U2, lbl_U2_silos_99));
		tm_silos2viewData.put(100, composeSilosData(cs_U2_100, imgSilos_U2, lbl_U2_silos_100));
		tm_silos2viewData.put(101, composeSilosData(cs_U2_101, imgSilos_U2, lbl_U2_silos_101));
		tm_silos2viewData.put(102, composeSilosData(cs_U2_102, imgSilos_U2, lbl_U2_silos_102));
		tm_silos2viewData.put(103, composeSilosData(cs_U2_103, imgSilos_U2, lbl_U2_silos_103));
		tm_silos2viewData.put(104, composeSilosData(cs_U2_104, imgSilos_U2, lbl_U2_silos_104));
		tm_silos2viewData.put(105, composeSilosData(cs_U2_105, imgSilos_U2, lbl_U2_silos_105));
		tm_silos2viewData.put(106, composeSilosData(cs_U2_106, imgSilos_U2, lbl_U2_silos_106));
		tm_silos2viewData.put(107, composeSilosData(cs_U2_107, imgSilos_U2, lbl_U2_silos_107));
		tm_silos2viewData.put(108, composeSilosData(cs_U2_108, imgSilos_U2, lbl_U2_silos_108));
		tm_silos2viewData.put(109, composeSilosData(cs_U2_109, imgSilos_U2, lbl_U2_silos_109));
		tm_silos2viewData.put(110, composeSilosData(cs_U2_110, imgSilos_U2, lbl_U2_silos_110));
		tm_silos2viewData.put(111, composeSilosData(cs_U2_111, imgSilos_U2, lbl_U2_silos_111));
		tm_silos2viewData.put(112, composeSilosData(cs_U2_112, imgSilos_U2, lbl_U2_silos_112));
		tm_silos2viewData.put(113, composeSilosData(cs_U2_113, imgSilos_U2, lbl_U2_silos_113));
		tm_silos2viewData.put(114, composeSilosData(cs_U2_114, imgSilos_U2, lbl_U2_silos_114));
		tm_silos2viewData.put(115, composeSilosData(cs_U2_115, imgSilos_U2, lbl_U2_silos_115));
		tm_silos2viewData.put(116, composeSilosData(cs_U2_116, imgSilos_U2, lbl_U2_silos_116));
		tm_silos2viewData.put(117, composeSilosData(cs_U2_117, imgSilos_U2, lbl_U2_silos_117));
		tm_silos2viewData.put(118, composeSilosData(cs_U2_118, imgSilos_U2, lbl_U2_silos_118));
		tm_silos2viewData.put(119, composeSilosData(cs_U2_119, imgSilos_U2, lbl_U2_silos_119));
		tm_silos2viewData.put(120, composeSilosData(cs_U2_120, imgSilos_U2, lbl_U2_silos_120));
	}
	
	private void setToolTipSilos()
	{
		for (Map.Entry<Integer, SILOS_ViewData> entry : tm_silos2viewData.entrySet())
		{
			SILOS_ViewData data = entry.getValue();
			SILOS_ProdData dataProd = getProdottoBySilos(entry.getKey());
			
			if (dataProd != null)
			{
				data.getSilos().setFill(Paint.valueOf("0x26e04fff")); //colore verde
				Tooltip.install(data.getLblSilos(), new Tooltip(dataProd.getCodice() + " - " + dataProd.getNome()));
			}
			else
				data.getSilos().setFill(Paint.valueOf("0xe11a1aff")); //colore verde
		}
	}
	
	private SILOS_ViewData composeSilosData(Circle silosCircle, ImageView padre, Label label)
	{
		SILOS_ViewData data = new SILOS_ViewData();
		
		data.setSilos(silosCircle);
		data.setGsPadre(padre);
		data.setLblSilos(label);
		
		return data;
	}
	
	private void initTableSilos()
	{
		jtSilosData.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		jtSilosData.getItems().clear();
		
		colIdSilos.setCellValueFactory(item -> item.getValue().idSilosProperty());
		colCodiceProd.setCellValueFactory(item -> item.getValue().codiceProdProperty());
		colNomeProd.setCellValueFactory(item -> item.getValue().nomeProdProperty());
	}
	
	private void fillTableSilos(ArrayList<SILOS_ProdData> al_data)
	{
		jtSilosData.getItems().clear();
		
		ArrayList<SILOS_TableRow> al_rows = new ArrayList<>();
		
		for (SILOS_ProdData data : al_data)
		{
			SILOS_TableRow row = new SILOS_TableRow();
			
			row.setIdSilos(Integer.toString(data.getIdSilos()));
			row.setCodiceProd(data.getCodice());
			row.setNomeProd(data.getNome());
			
			al_rows.add(row);
		}
		
		jtSilosData.setItems(FXCollections.observableList(al_rows));
		
		if (jtSilosData.getItems().size() == 1)
		{
			jtSilosData.getSelectionModel().select(0);
			jtSilosMouseClick(null);
		}
	}
	
	@FXML
	private void gsMouseClick(MouseEvent mouseEvent) //click su immagine esterna della giostra
	{
		ImageView eventSource = (ImageView)mouseEvent.getSource();
		String id_giostra = eventSource.getId();
		ArrayList<Integer> al_id_silos = getListaSilosSelGiostra(id_giostra);
		ArrayList<SILOS_ProdData> al_data_view = new ArrayList<>();
		
		for (SILOS_ProdData data : al_silos_prod)
			if (al_id_silos.contains(data.getIdSilos()))
				al_data_view.add(data);
			
		fillTableSilos(al_data_view);
		
		for (SILOS_ViewData viewData : tm_silos2viewData.values())
		{
			viewData.getSilos().setStroke(Paint.valueOf("0x000000ff")); //colore nero
			viewData.getSilos().setStrokeWidth(1d);
		}
		
		for (Integer id_silos : al_id_silos)
		{
			SILOS_ViewData viewData = tm_silos2viewData.get(id_silos);
			
			viewData.getSilos().setStroke(Paint.valueOf("0xff8800ff")); //colore arancione
			viewData.getSilos().setStrokeWidth(4d);
		}
	}
	
	private ArrayList<Integer> getListaSilosSelGiostra(String id_giostra)
	{
		ArrayList<Integer> al_out = new ArrayList<>();
		
		for (Map.Entry<Integer, SILOS_ViewData> entry : tm_silos2viewData.entrySet())
			if (entry.getValue().getGsPadre().getId().equals(id_giostra))
				al_out.add(entry.getKey());
		
		return al_out;
	}
	
	@FXML
	private void mainContainerMouseClick(MouseEvent mouseEvent) //click sullo schema della cucina colori
	{
		for (SILOS_ViewData viewData : tm_silos2viewData.values())
		{
			viewData.getSilos().setStroke(Paint.valueOf("0x000000ff")); //colore nero
			viewData.getSilos().setStrokeWidth(1d);
		}
		
		fillTableSilos(al_silos_prod);
		
		jbEditColorante.setDisable(true);
		jbRemoveColorante.setDisable(true);
	}
	
	@FXML
	private void gsSilosMouseClick(MouseEvent mouseEvent) //click su cerchi dei silos della giostra
	{
		Circle eventSource = (Circle)mouseEvent.getSource();
		String id_silos = eventSource.getId();
		Integer i_id_silos = getIdSilosSelected(id_silos, true);
		ArrayList<SILOS_ProdData> al_data_view = new ArrayList<>();
		
		for (SILOS_ViewData viewData : tm_silos2viewData.values())
		{
			viewData.getSilos().setStroke(Paint.valueOf("0x000000ff")); //colore nero
			viewData.getSilos().setStrokeWidth(1d);
		}
		
		if (i_id_silos == null)
		{
			fillTableSilos(new ArrayList<>());
			
			jbEditColorante.setDisable(false);
			jbRemoveColorante.setDisable(true);
			
			return;
		}
		
		for (SILOS_ProdData data : al_silos_prod)
			if (data.getIdSilos() == i_id_silos)
				al_data_view.add(data);
			
		fillTableSilos(al_data_view);
		
		SILOS_ViewData viewData = tm_silos2viewData.get(i_id_silos);
		
		if (viewData == null)
			return;
		
		viewData.getSilos().setStroke(Paint.valueOf("0xff8800ff")); //colore arancione
		viewData.getSilos().setStrokeWidth(4d);
		
		jbEditColorante.setDisable(false);
		jbRemoveColorante.setDisable(false);
	}
	
	private Integer getIdSilosSelected(String id_silos, boolean isCircle)
	{
		for (Map.Entry<Integer, SILOS_ViewData> entry : tm_silos2viewData.entrySet())
		{
			if (isCircle)
				if (entry.getValue().getSilos().getId().equals(id_silos))
					return entry.getKey();
				
			if (entry.getValue().getLblSilos().getId().equals(id_silos))
				return entry.getKey();
		}
		
		return null;
	}
	
	@FXML
	private void lblSilosMouseClick(MouseEvent mouseEvent) //click sulle label dei silos della giostra
	{
		Label eventSource = (Label)mouseEvent.getSource();
		String id_silos = eventSource.getId();
		Integer i_id_silos = getIdSilosSelected(id_silos, false);
		ArrayList<SILOS_ProdData> al_data_view = new ArrayList<>();
		
		for (SILOS_ViewData viewData : tm_silos2viewData.values())
		{
			viewData.getSilos().setStroke(Paint.valueOf("0x000000ff")); //colore nero
			viewData.getSilos().setStrokeWidth(1d);
		}
		
		if (i_id_silos == null)
		{
			fillTableSilos(new ArrayList<>());
			
			jbEditColorante.setDisable(false);
			jbRemoveColorante.setDisable(true);
			
			return;
		}
		
		for (SILOS_ProdData data : al_silos_prod)
			if (data.getIdSilos() == i_id_silos)
				al_data_view.add(data);
		
		fillTableSilos(al_data_view);
		
		SILOS_ViewData viewData = tm_silos2viewData.get(i_id_silos);
		
		if (viewData == null)
			return;
		
		viewData.getSilos().setStroke(Paint.valueOf("0xff8800ff")); //colore arancione
		viewData.getSilos().setStrokeWidth(4d);
		
		jbEditColorante.setDisable(false);
		jbRemoveColorante.setDisable(false);
	}
	
	@FXML
	private void jtSilosMouseClick(MouseEvent mouseEvent)
	{
		for (SILOS_ViewData viewData : tm_silos2viewData.values())
		{
			viewData.getSilos().setStroke(Paint.valueOf("0x000000ff")); //colore nero
			viewData.getSilos().setStrokeWidth(1d);
		}
		
		SILOS_TableRow sel_row = jtSilosData.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
			return;
		
		int id_silos = Integer.parseInt(sel_row.getIdSilos());
		SILOS_ViewData viewData = tm_silos2viewData.get(id_silos);
		
		if (viewData == null)
			return;
		
		viewData.getSilos().setStroke(Paint.valueOf("0xff8800ff")); //colore arancione
		viewData.getSilos().setStrokeWidth(4d);
		
		jbEditColorante.setDisable(false);
		jbRemoveColorante.setDisable(false);
	}
	
	@FXML
	private void jbEditColoranteClick(MouseEvent mouseEvent)
	{
		//TODO: dare anche possibilità per caricare prodotto su un silos vuoto (che non compare nella tabella)
		SILOS_TableRow sel_row = jtSilosData.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Nessun silos selezionato",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		int id_silos = Integer.parseInt(sel_row.getIdSilos());
		
		changeColoranteSilos(id_silos);
	}
	
	private void changeColoranteSilos(int id_silos)
	{
		Boolean b_res = DialogCreator.showConfirmDialog("Attenzione",
				"Sei sicuro di voler modificare il colorante del silos selezionato?",
				"", "Si", "No");
		
		if (b_res == null || !b_res)
			return;
		
		String codice_prod = null;
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("InfoProdotti.fxml"));
			Parent root = loader.load();
			InfoProdottiController controller = loader.getController();
			
			controller.initView(null, null, 2);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			TreeMap<String, String> tm_prod_sel = controller.getProdottoCopia();
			
			if (tm_prod_sel == null)
				return;
			
			codice_prod = tm_prod_sel.get("prodotto").split(" - ")[0].trim();
			
			if (!SILOS_GestioneQ.checkProdottoSel(codice_prod))
			{
				DialogCreator.showAlertDialog("Attenzione",
						"Il prodotto selezionato non è un colorante oppure è già presente a silos",
						"", Alert.AlertType.WARNING);
				
				return;
			}
		}
		catch (IOException e)
		{
			e.printStackTrace();
			NetLogger.getInstance().addLogString("Errore apertura finestra InfoProdotti");
			NetLogger.getInstance().addExceptionLogString(LogType.IO_EXC, e, "");
			DialogCreator.showAlertDialog("Errore",
					"Errore durante l'apertura della finestra di selezione del prodotto",
					"", Alert.AlertType.ERROR);
		}
		
		if (codice_prod == null)
			return;
		
		if (!SILOS_GestioneQ.changeColoranteSilos(id_silos, codice_prod))
		{
			DialogCreator.showAlertDialog("Errore",
					"Errore durante il cambio del colorante sul silos selezionato",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		initData();
		
		for (SILOS_TableRow row : jtSilosData.getItems())
			if (row.getIdSilos().equals(Integer.toString(id_silos)))
			{
				jtSilosData.getSelectionModel().select(row);
				
				break;
			}
		
		DialogCreator.showAlertDialog("",
				"Chiudere il lotto manuale attualmente aperto e aprire il lotto con collocazione \"Silos\"",
				"", Alert.AlertType.INFORMATION);
		
		try
		{
			FXMLLoader loader = new FXMLLoader(CucinaColoriGestione.class.getResource("ScaricoProdotto.fxml"));
			Parent root = loader.load();
			ScaricoProdottoController controller = loader.getController();
			
			controller.selColorante(codice_prod);
			
			Scene scene = new Scene(root);
			Stage stage_new = new Stage();
			
			stage_new.setScene(scene);
			stage_new.setResizable(false);
			stage_new.centerOnScreen();
			stage_new.showAndWait();
			
			initData();
		}
		catch (IOException e)
		{
			e.printStackTrace();
			NetLogger.getInstance().addLogString("Errore apertura finestra ScaricoProdotto");
			NetLogger.getInstance().addExceptionLogString(LogType.IO_EXC, e, "");
			DialogCreator.showAlertDialog("Errore",
					"Errore durante l'apertura della finestra di scarico del prodotto",
					"", Alert.AlertType.ERROR);
		}
	}
	
	@FXML
	private void jbRemoveColoranteClick(MouseEvent mouseEvent)
	{
		SILOS_TableRow sel_row = jtSilosData.getSelectionModel().getSelectedItem();
		
		if (sel_row == null)
		{
			DialogCreator.showAlertDialog("Attenzione",
					"Nessun silos selezionato",
					"", Alert.AlertType.WARNING);
			
			return;
		}
		
		int id_silos = Integer.parseInt(sel_row.getIdSilos());
		Boolean b_res = DialogCreator.showConfirmDialog("Attenzione",
				"Sei sicuro di voler rimuovere il colorante dal silos selezionato?",
				"", "Si", "No");
		
		if (b_res == null || !b_res)
			return;
		
		if (!SILOS_GestioneQ.removeColoranteSilos(id_silos))
		{
			DialogCreator.showAlertDialog("Errore",
					"Errore durante la rimozione del colorante dal silos",
					"", Alert.AlertType.ERROR);
			
			return;
		}
		
		DialogCreator.showAlertDialog("",
				"Colorante rimosso correttamente dal silos",
				"", Alert.AlertType.INFORMATION);
		
		initData();
	}
}