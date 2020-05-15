package arrivi.beans;

import fornitore.beans.Fornitore;

public class InserimentoArriviProdotto
{
	private String codice = "";
	private String nome = "";
	private String lotto = "";
	private int numeroLotti = -1;
	private double pesoLotto = -1;
	private Fornitore fornitore = null;
	private double qtaOrdinata = -1;
	private double qtaArrivata = -1;
	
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
	
	public double getQtaOrdinata()
	{
		return qtaOrdinata;
	}
	
	public void setQtaOrdinata(double qtaOrdinata)
	{
		this.qtaOrdinata = qtaOrdinata;
	}
	
	public double getQtaArrivata()
	{
		return qtaArrivata;
	}
	
	public void setQtaArrivata(double qtaArrivata)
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
	
	public double getPesoLotto()
	{
		return pesoLotto;
	}
	
	public void setPesoLotto(double pesoLotto)
	{
		this.pesoLotto = pesoLotto;
	}
	
	
}
