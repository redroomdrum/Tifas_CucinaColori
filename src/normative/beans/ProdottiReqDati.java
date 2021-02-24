package normative.beans;

import java.util.ArrayList;

public class ProdottiReqDati
{
	private Integer idNormativa = null;
	private boolean attiva = true;
	private String normativa = "";
	private String anno = "";
	private String versione = "";
	private String valoreClasse = "";
	private String valoreVal = "";
	private String testoVal = "";
	private final ArrayList<String> valoreOpz = new ArrayList<>();
	private int valId = 0;
	
	public String getNormativa()
	{
		return normativa;
	}
	
	public void setNormativa(String normativa)
	{
		this.normativa = normativa;
	}
	
	public String getAnno()
	{
		return anno;
	}
	
	public void setAnno(String anno)
	{
		this.anno = anno;
	}
	
	public String getVersione()
	{
		return versione;
	}
	
	public void setVersione(String versione)
	{
		this.versione = versione;
	}
	
	public String getValoreClasse()
	{
		return valoreClasse;
	}
	
	public void setValoreClasse(String valoreClasse)
	{
		this.valoreClasse = valoreClasse;
	}
	
	public String getValoreVal()
	{
		return valoreVal;
	}
	
	public void setValoreVal(String valoreVal)
	{
		this.valoreVal = valoreVal;
	}
	
	public String getTestoVal()
	{
		return testoVal;
	}
	
	public void setTestoVal(String testoVal)
	{
		this.testoVal = testoVal;
	}
	
	public int getValId()
	{
		return valId;
	}
	
	public void setValId(int valId)
	{
		this.valId = valId;
	}
	
	public ArrayList<String> getValoreOpz()
	{
		return valoreOpz;
	}
	
	public void addValoreOpz(String s)
	{
		if (!valoreOpz.contains(s))
			valoreOpz.add(s);
	}
	
	public Integer getIdNormativa()
	{
		return idNormativa;
	}
	
	public void setIdNormativa(Integer idNormativa)
	{
		this.idNormativa = idNormativa;
	}
	
	public boolean isAttiva()
	{
		return attiva;
	}
	
	public void setAttiva(boolean attiva)
	{
		this.attiva = attiva;
	}
}