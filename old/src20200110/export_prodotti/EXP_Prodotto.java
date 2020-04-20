package export_prodotti;

import java.util.HashMap;
import java.util.Map;
import my.metodi.Metodi;

public class EXP_Prodotto 
{
    private String codice = "";
    private String nome = "";
    private String fornitore = "";
    private String classeSpec = "";
    private String lotto = "";
    private int sommaQtaLotto = 0;
    private HashMap<String, Double> hmDataBolla2Prezzo = new HashMap<>();
    private Metodi met = new Metodi();
    private String tipo = "";

    public String getCodice() 
    {
	return codice;
    }

    public void setCodice(String codice) 
    {
	this.codice = codice;
    }

    public String getFornitore() 
    {
	return fornitore;
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore = fornitore;
    }

    public String getClasseSpec() 
    {
	return classeSpec;
    }

    public void setClasseSpec(String classeSpec)
    {
	this.classeSpec = classeSpec;
    }

    public String getLotto() 
    {
	return lotto;
    }

    public void setLotto(String lotto) 
    {
	this.lotto = lotto;
    }

    public int getSommaQtaLotto() 
    {
	return sommaQtaLotto;
    }

    public void setSommaQtaLotto(int sommaQtaLotto)
    {
	this.sommaQtaLotto = sommaQtaLotto;
    }

    public String getNome()
    {
	return nome;
    }

    public void setNome(String nome) 
    {
	this.nome = nome;
    }
    
    public void addDataBolla(String s_data)
    {
	hmDataBolla2Prezzo.put(s_data, null);
    }
    
    public void setPrezzoDataBolla(String s_data, double d_prezzo)
    {
	hmDataBolla2Prezzo.replace(s_data, d_prezzo);
    }

    public HashMap<String, Double> getHmDataBolla2Prezzo() 
    {
	return hmDataBolla2Prezzo;
    }
    
    public double getPrezzo()
    {
	double d_out = 0d;
	
	for (Map.Entry<String, Double> entry : hmDataBolla2Prezzo.entrySet())
	    if (entry.getValue() != null)
		d_out += entry.getValue();
	
	return met.approssimaDouble((d_out / hmDataBolla2Prezzo.size()) * sommaQtaLotto, 2);
    }

    public String getTipo()
    {
	return tipo;
    }

    public void setTipo(String tipo)
    {
	this.tipo = tipo;
    }
    
    
}