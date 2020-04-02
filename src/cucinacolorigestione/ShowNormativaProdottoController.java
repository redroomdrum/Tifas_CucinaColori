package cucinacolorigestione;

import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.ResourceBundle;
import java.util.Vector;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import jfx_table_row.NormativaProdottoTRow;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

public class ShowNormativaProdottoController implements Initializable
{
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private String codice_prodotto = "";
    private String codice_fornitore = "";
    private ArrayList<ProdottiReqDati> al_pr_req = new ArrayList<>();
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    private boolean stayOpen = false;
    
    @FXML
    private TableView<NormativaProdottoTRow> jt_view;
    @FXML
    private TableColumn<NormativaProdottoTRow, String> colNormativa;
    @FXML
    private TableColumn<NormativaProdottoTRow, String> colAnno;
    @FXML
    private TableColumn<NormativaProdottoTRow, String> colVersione;
    @FXML
    private TableColumn<NormativaProdottoTRow, String> colClasse;
    @FXML
    private TableColumn<NormativaProdottoTRow, String> colConform;
    @FXML
    private TableColumn<NormativaProdottoTRow, String> colCommenti;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) { }
    
    public void initView(String codice_prodotto, String codice_fornitore)
    {
	this.codice_prodotto = codice_prodotto;
	this.codice_fornitore = codice_fornitore;
	
	initTable();
	
	stayOpen = getDati();
	
	if (stayOpen)	
	    insertDatiInTable();
    }
    
    public boolean hasToStayOpen()
    {
	return stayOpen;
    }
    
    private void initTable()
    {
	jt_view.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_view.getItems().clear();
	
	colNormativa.setCellValueFactory(new PropertyValueFactory<>("normativa"));
	colAnno.setCellValueFactory(new PropertyValueFactory<>("anno"));
	colVersione.setCellValueFactory(new PropertyValueFactory<>("versione"));
	colClasse.setCellValueFactory(new PropertyValueFactory<>("classe"));
	colConform.setCellValueFactory(new PropertyValueFactory<>("conformita"));
	colCommenti.setCellValueFactory(new PropertyValueFactory<>("commenti"));
    }
    
    private boolean getDati()
    {
        boolean out = false;
	
	try
	{
	    ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);
	    String s_sql_select = ""
                    + "SELECT pnorm.nome, pnorm.anno, "
                    + "pnorm.versione, pc.valore, pval.valore, pval.testo, "
                    + " popz.valore, pval.id, pc.id  "
                    + "FROM prodotti_req_ncv pncv "
                    + "INNER JOIN prodotti_req_normativa pnorm ON pnorm.id = pncv.id_normativa "
                    + "INNER JOIN prodotti_req_classe pc ON pncv.id_classe = pc.id " 
                    + "INNER JOIN prodotti_req_valori pval ON pncv.id_valore = pval.id "
                    + "LEFT JOIN prodotti_req_prod2opz p2o ON pncv.id_normativa = p2o.id_normativa "
                    + "AND pncv.id_classe = p2o.id_classe AND pncv.codice_prodotto = p2o.codice_prodotto  "
                    + " AND pncv.codice_fornitore = p2o.codice_fornitore "
                    + "LEFT JOIN prodotti_req_opzioni popz on popz.id = p2o.id_opzione "
                    + "WHERE pncv.codice_prodotto = '" + codice_prodotto 
		    + "' AND pncv.codice_fornitore = '" + codice_fornitore + "' "
		    + "UNION ALL "
		    + "SELECT pci.normativa, pci.data, pci.versione, NULL, NULL, pci.esito_text, pci.commenti, "
		    + "NULL, NULL "
		    + "FROM prodotti2controllo_icea pci "
		    + "WHERE pci.codice_prodotto = '" + codice_prodotto 
		    + "' AND pci.codice_fornitore = '" + codice_fornitore + "'";
            System.out.println(s_sql_select);
            Vector<Hashtable<String, String>> v_res = con.getResult(s_sql_select);
            con.close();
	    
	    int i_last_insert_index = -1;
	    
	    if (!v_res.isEmpty())
	    {
                out = true;
		
		for (int i = 0; i < v_res.size(); i++)
                {
                    Hashtable<String, String> ht = v_res.get(i);
                    String s_normativa = ht.get("pnorm.nome");
                    
                    String s_anno = "";
                    if (ht.get("pnorm.anno") != null)
                        s_anno = ht.get("pnorm.anno");
                    
                    String s_versione = "";
                    if (ht.get("pnorm.versione") != null)
                        s_versione = ht.get("pnorm.versione");
                    
                    String s_valoreClasse = ht.get("pc.valore");
                    
                    String s_valoreVal = "";
                    if (ht.get("pval.valore") != null)
                        s_valoreVal = ht.get("pval.valore");
                    
                    String s_testoVal = "";
                    if (ht.get("pval.testo") != null)
                        s_testoVal = ht.get("pval.testo");
                    
                    String s_valoreOpz = ht.get("popz.valore");
                    String s_val_id = ht.get("pval.id");

                    if (i == 0)
                    {
                        ProdottiReqDati prd_temp = new ProdottiReqDati();

                        if (s_valoreOpz != null)
                            prd_temp.addValoreOpz(s_valoreOpz);

                        prd_temp.setAnno(s_anno);
                        prd_temp.setNormativa(s_normativa);
                        prd_temp.setTestoVal(s_testoVal);
			
			if (s_val_id != null)
			    prd_temp.setValId(Integer.parseInt(s_val_id));
			
                        prd_temp.setValoreClasse(s_valoreClasse);
                        prd_temp.setValoreVal(s_valoreVal);
                        prd_temp.setVersione(s_versione);

                        al_pr_req.add(prd_temp);
                        i_last_insert_index++;
                    }
                    else
                    {
                        ProdottiReqDati prd_temp = al_pr_req.get(i_last_insert_index);
                        
                        if (s_val_id != null && prd_temp.getValId() == Integer.parseInt(s_val_id) &&
                                prd_temp.getValoreClasse().equals(s_valoreClasse) &&
                                s_valoreOpz != null)
                        {
                            
                            prd_temp.addValoreOpz(s_valoreOpz);
                            
                            al_pr_req.remove(i_last_insert_index);
                            al_pr_req.add(prd_temp);
                        }
                        else
                        {
                            prd_temp = new ProdottiReqDati();

                            if (s_valoreOpz != null)
                                prd_temp.addValoreOpz(s_valoreOpz);

                            prd_temp.setAnno(s_anno);
                            prd_temp.setNormativa(s_normativa);
                            prd_temp.setTestoVal(s_testoVal);			    
			    
			    if (s_val_id != null)
				prd_temp.setValId(Integer.parseInt(s_val_id));
			    
                            prd_temp.setValoreClasse(s_valoreClasse);
                            prd_temp.setValoreVal(s_valoreVal);
                            prd_temp.setVersione(s_versione);

                            al_pr_req.add(prd_temp);
                            i_last_insert_index++;
                        }
                    }
                }
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	
	return out;
    }
    
    private void insertDatiInTable()
    {
	for (ProdottiReqDati prd : al_pr_req)
	{
	    NormativaProdottoTRow row = new NormativaProdottoTRow();
	    
	    if (!isElementPresent("norm", prd.getNormativa()))
		row.setNormativa(prd.getNormativa());
	    
	    if (!isElementPresent("anno", prd.getAnno()))
		row.setAnno(prd.getAnno());
	    
	    if (!isElementPresent("ver", prd.getVersione()))
		row.setVersione(prd.getVersione());
	    
	    row.setClasse(prd.getValoreClasse());
	    
	    if (!prd.getValoreVal().isEmpty() && !prd.getTestoVal().isEmpty())
		row.setConformita(prd.getValoreVal() + " - " + prd.getTestoVal());
	    else if (!prd.getValoreVal().isEmpty())
		row.setConformita(prd.getValoreVal());
	    else if (!prd.getTestoVal().isEmpty())
		row.setConformita(prd.getTestoVal());
	    
	    ArrayList<String> al = prd.getValoreOpz();
	    String s_opz = "";
	    
	    if (al.size() == 1)
                s_opz = al.get(0);
	    else if (al.isEmpty())
		s_opz = "";
	    else
		for (int i = 0; i < al.size(); i++)
		{
		    if (i == 0)
			s_opz += al.get(i);
		    else
			s_opz += "\n" + al.get(i);
		}
	    
	    row.setCommenti(s_opz);
	    
	    jt_view.getItems().add(row);
	}
    }
    
    private boolean isElementPresent(String nome, String val)
    {
	if (!jt_view.getItems().isEmpty())
	    for (int i = 0; i < jt_view.getItems().size(); i++)
	    {
		NormativaProdottoTRow row = jt_view.getItems().get(i);
		
		switch (nome)
		{
		    case "norm":
			if (row.getNormativa().equals(val))
			    return true;
			break;
		    case "anno":
			if (row.getAnno().equals(val))
			    return true;
			break;
		    case "ver":
			if (row.getVersione().equals(val))
			    return true;
			break;
		    default:
			break;
		}
	    }
	
	return false;
    }
}