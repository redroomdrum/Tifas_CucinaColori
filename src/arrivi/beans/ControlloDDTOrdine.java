package arrivi.beans;

import java.time.LocalDate;

/**
 * @author t.bernasconi
 */
public class ControlloDDTOrdine
{
	private Integer idProdottiIn = null;
	private int idOrdine = -1;
	private LocalDate dataOrdine = null;
	private String codice = "";
	private String nome = "";
	private String lotto = "";
	private int numeroLotti = -1;
	private double pesoLotto = -1;
	private double qtaOrdinata = -1;
	private Double prezzo = null;
	
	public Integer getIdProdottiIn()
	{
		return idProdottiIn;
	}
	
	public void setIdProdottiIn(Integer idProdottiIn)
	{
		this.idProdottiIn = idProdottiIn;
	}
	
	public int getIdOrdine()
	{
		return idOrdine;
	}
	
	public void setIdOrdine(int idOrdine)
	{
		this.idOrdine = idOrdine;
	}
	
	public LocalDate getDataOrdine()
	{
		return dataOrdine;
	}
	
	public void setDataOrdine(LocalDate dataOrdine)
	{
		this.dataOrdine = dataOrdine;
	}
	
	public String getCodice()
	{
		return codice;
	}
	
	public void setCodice(String codice)
	{
		this.codice = codice;
	}
	
	public String getNome()
	{
		return nome;
	}
	
	public void setNome(String nome)
	{
		this.nome = nome;
	}
	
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
	
	public double getQtaOrdinata()
	{
		return qtaOrdinata;
	}
	
	public void setQtaOrdinata(double qtaOrdinata)
	{
		this.qtaOrdinata = qtaOrdinata;
	}
	
	public Double getPrezzo()
	{
		return prezzo;
	}
	
	public void setPrezzo(Double prezzo)
	{
		this.prezzo = prezzo;
	}
}