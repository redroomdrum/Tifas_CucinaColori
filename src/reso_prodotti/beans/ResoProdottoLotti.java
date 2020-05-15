package reso_prodotti.beans;

/**
 * @author t.bernasconi
 */
public class ResoProdottoLotti
{
	private String lotto = "";
	private int numeroLotti = -1;
	private double pesoLotto = -1;
	
	public String getLotto()
	{
		return lotto;
	}
	
	public void setLotto(String lotto)
	{
		this.lotto = lotto;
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