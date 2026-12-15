package metier;

public record Lien(EnumTypeLien type, Classe source, Classe cible, EnumSens sens, String multSource, String multCible, String roleSource, String roleCible, Classe classeAssociation)
{
    public Lien
    {
        if (type == null || source == null || cible == null)
            throw new IllegalArgumentException("Un lien doit avoir un type, une source et une cible");

        if (sens == null)
            sens = EnumSens.AUCUN;

        if (sens == EnumSens.AUCUN && type != EnumTypeLien.ASSOCIATION)
            sens = EnumSens.SOURCE_VERS_CIBLE;

        if (type != EnumTypeLien.ASSOCIATION)
        {
            multSource        = null;
            multCible         = null;
            roleSource        = null;
            roleCible         = null;
            classeAssociation = null;
        }
    }

    public Lien sansClasseAssociation()
    {
        return new Lien(type, source, cible, sens, multSource, multCible, roleSource, roleCible, null);
    }
}