package export_prodotti.generator;

import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class EXP_GiacProdottoStock
{
	private String codice = "";
	private String nome = "";
	private String fornitore = "";
	private String tipo = "";
	private String classe = "";
	private TreeMap<String, Double> tm_lotti2qta = new TreeMap<>();
	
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
	
	public String getFornitore()
	{
		return fornitore;
	}
	
	public void setFornitore(String fornitore)
	{
		this.fornitore = fornitore;
	}
	
	public void addLotto2Qta(String lotto, double qta)
	{
		if (!tm_lotti2qta.containsKey(lotto))
			tm_lotti2qta.put(lotto, qta);
	}
	
	public TreeMap<String, Double> getLotti2Qta()
	{
		return tm_lotti2qta;
	}
	
	public String getTipo()
	{
		return tipo;
	}
	
	public void setTipo(String tipo)
	{
		this.tipo = tipo;
	}
	
	public String getClasse()
	{
		return classe;
	}
	
	public void setClasse(String classe)
	{
		this.classe = classe;
	}
}