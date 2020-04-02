package fornitore;

import java.util.ArrayList;

/**
 *
 * @author t.bernasconi
 */
public class FornitoreProdotto 
{
    private String codice_prodotto = "";
    private String nome_prodotto = "";
    private ArrayList<Fornitore> al_fornitori = new ArrayList<>();

    public String getCodiceProdotto()
    {
	return codice_prodotto;
    }

    public void setCodiceProdotto(String codice)
    {
	this.codice_prodotto = codice;
    }

    public String getNomeProdotto()
    {
	return nome_prodotto;
    }

    public void setNomeProdotto(String nome)
    {
	this.nome_prodotto = nome;
    }
    
    public ArrayList<Fornitore> getListaFornitori()
    {
	return al_fornitori;
    }
    
    public void addFornitore(Fornitore f)
    {
	al_fornitori.add(f);
    }
}