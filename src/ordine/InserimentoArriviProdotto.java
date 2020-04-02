package ordine;

import fornitore.Fornitore;

public class InserimentoArriviProdotto
{
    private String codice = "";
    private String nome = "";
    private String lotto = "";
    private int numeroLotti = -1;
    private int pesoLotto = -1;
    private Fornitore fornitore = null;
    private int qtaOrdinata = -1;
    private int qtaArrivata = -1;

    public String getCodice()
    {
	return codice;
    }

    public void setCodice(String codice)
    {
	this.codice = codice;
    }

    public String getLotto()
    {
	return lotto;
    }

    public void setLotto(String lotto)
    {
	this.lotto = lotto;
    }

    public String getNome()
    {
	return nome;
    }

    public void setNome(String nome)
    {
	this.nome = nome;
    }

    public Fornitore getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(Fornitore fornitore)
    {
	this.fornitore = fornitore;
    }

    public int getQtaOrdinata()
    {
	return qtaOrdinata;
    }

    public void setQtaOrdinata(int qtaOrdinata)
    {
	this.qtaOrdinata = qtaOrdinata;
    }

    public int getQtaArrivata()
    {
	return qtaArrivata;
    }

    public void setQtaArrivata(int qtaArrivata)
    {
	this.qtaArrivata = qtaArrivata;
    }

    public int getNumeroLotti()
    {
	return numeroLotti;
    }

    public void setNumeroLotti(int numeroLotti)
    {
	this.numeroLotti = numeroLotti;
    }

    public int getPesoLotto()
    {
	return pesoLotto;
    }

    public void setPesoLotto(int pesoLotto)
    {
	this.pesoLotto = pesoLotto;
    }
    
    
}
