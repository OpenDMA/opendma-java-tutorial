package org.opendma.tutorial;

import org.opendma.api.OdmaContainable;
import org.opendma.api.OdmaFolder;
import org.opendma.api.OdmaId;
import org.opendma.api.OdmaRepository;
import org.opendma.api.OdmaSession;

import com.xaldon.opendma.xmlrepo.XmlRepositorySessionProvider;

public class Lession11_PrintFolderContent
{

    public static void main(String[] args) throws Exception
    {
        Lession11_PrintFolderContent lession = new Lession11_PrintFolderContent();
        lession.run();
    }
    
    private void run() throws Exception
    {

        // get Session
        XmlRepositorySessionProvider sessionProvider = new XmlRepositorySessionProvider();
        sessionProvider.setClasspathResource("SampleRepository.xml");
        OdmaSession session = sessionProvider.getSession();

        try
        {

            // get the repository by ID
            OdmaId repoId = new OdmaId("sample-repo");
            OdmaRepository repo = session.getRepository(repoId);

            // print inheritance tree
            if(repo.getRootFolder() != null)
            {
                iterativePrintFolderContent(repo.getRootFolder(),0);
            }
            else
            {
                System.out.println("This repository does not have a folder tree.");
            }
            
        }
        finally
        {
            // always close the session
            session.close();
        }

    }

    protected void iterativePrintFolderContent(OdmaFolder folder, int indent)
    {
        StringBuffer indentStr = new StringBuffer(indent*4);
        for(int i = 0; i < (indent*4); i++)
        {
            indentStr.append(" ");
        }
        System.out.println(indentStr.toString() + "-" + folder.getTitle());
        for(OdmaContainable containable : folder.getContainees())
        {
            System.out.println(indentStr.toString() + "    = ID " + containable.getId() + " [" + containable.getOdmaClass().getQName() + "]");
        }
        for(OdmaFolder subFolder : folder.getSubFolders())
        {
            iterativePrintFolderContent(subFolder,indent+1);
        }
    }

}
