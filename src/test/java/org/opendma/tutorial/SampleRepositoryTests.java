package org.opendma.tutorial;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import org.junit.Test;
import org.opendma.api.OdmaAssociation;
import org.opendma.api.OdmaChoiceValue;
import org.opendma.api.OdmaClass;
import org.opendma.api.OdmaContainable;
import org.opendma.api.OdmaDocument;
import org.opendma.api.OdmaFolder;
import org.opendma.api.OdmaId;
import org.opendma.api.OdmaObject;
import org.opendma.api.OdmaPropertyInfo;
import org.opendma.api.OdmaQName;
import org.opendma.api.OdmaRepository;
import org.opendma.api.OdmaSearchResult;
import org.opendma.api.OdmaSession;
import org.opendma.tck.OdmaTechnologyCompatibilityKit;

import com.xaldon.opendma.xmlrepo.Adaptor;

public class SampleRepositoryTests {
    
    @Test
    public void testConnect() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        session.close();
    }
    
    @Test
    public void testRepository() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        assertNotNull(session.getRepositoryIds());
        assertEquals(1,session.getRepositoryIds().size());
        OdmaId repoId = session.getRepositoryIds().get(0);
        assertNotNull(repoId);
        OdmaRepository repo = session.getRepository(repoId);
        assertNotNull(repo);
        List<String> failures = OdmaTechnologyCompatibilityKit.verifyOdmaRepository(repo);
        assertTrue("Failed verifying repository: "+failures, failures.isEmpty());
        session.close();
    }
    
    @Test
    public void testClassHierarchy() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        OdmaId repoId = session.getRepositoryIds().get(0);
        OdmaRepository repo = session.getRepository(repoId);
        OdmaClass rootClass = repo.getRootClass();
        verifyClassTree(rootClass);
        session.close();
    }

    private void verifyClassTree(OdmaClass clazz) {
        List<String> failures = OdmaTechnologyCompatibilityKit.verifyOdmaClass(clazz);
        assertTrue("Failed verifying clazz "+clazz.getId()+": "+failures, failures.isEmpty());
        for(OdmaPropertyInfo pi : clazz.getProperties()) {
            failures = OdmaTechnologyCompatibilityKit.verifyOdmaPropertyInfo(pi);
            assertTrue("Failed verifying property info "+pi.getId()+": "+failures, failures.isEmpty());
            for(OdmaChoiceValue cv : pi.getChoices()) {
                failures = OdmaTechnologyCompatibilityKit.verifyOdmaChoiceValue(cv);
                assertTrue("Failed verifying choice value "+cv.getId()+": "+failures, failures.isEmpty());
            }
        }
        for (OdmaClass child : clazz.getSubClasses()) {
            verifyClassTree(child);
        }
    }
    
    @Test
    public void testFolderHierarchy() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        OdmaId repoId = session.getRepositoryIds().get(0);
        OdmaRepository repo = session.getRepository(repoId);
        OdmaFolder rootFolder = repo.getRootFolder();
        verifyFolderTree(rootFolder);
        session.close();
    }

    private void verifyFolderTree(OdmaFolder folder) {
        List<String> failures = OdmaTechnologyCompatibilityKit.verifyOdmaFolder(folder);
        assertTrue("Failed verifying folder "+folder.getId()+": "+failures, failures.isEmpty());
        for (OdmaContainable cont : folder.getContainees()) {
            failures = OdmaTechnologyCompatibilityKit.verifyOdmaContainable(cont);
            assertTrue("Failed verifying containable "+cont.getId()+": "+failures, failures.isEmpty());
            if(cont instanceof OdmaDocument) {
                failures = OdmaTechnologyCompatibilityKit.verifyOdmaDocument(cont);
                assertTrue("Failed verifying document "+cont.getId()+": "+failures, failures.isEmpty());
            }
        }
        for (OdmaAssociation assoc : folder.getAssociations()) {
            failures = OdmaTechnologyCompatibilityKit.verifyOdmaAssociation(assoc);
            assertTrue("Failed verifying association "+assoc.getId()+": "+failures, failures.isEmpty());
        }
        for (OdmaFolder child : folder.getSubFolders()) {
            verifyFolderTree(child);
        }
    }
    
    @Test
    public void testGetObject() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        verifyObjectById(session, "sample-repo-object");
        verifyObjectById(session, "sample-repo-class");
        verifyObjectById(session, "sample-repo-name");
        verifyObjectById(session, "sample-repo-string");
        verifyObjectById(session, "sample-folder-root");
        verifyObjectById(session, "sample-folder-a");
        verifyObjectById(session, "sample-folder-b");
        verifyObjectById(session, "sample-folder-c");
        verifyObjectById(session, "hello-world-document");
        verifyObjectById(session, "hello-world-dacoel");
        verifyObjectById(session, "hello-world-association");
        verifyObjectById(session, "hello-world-versioncollection");
        verifyObjectById(session, "sample-document-a1");
        verifyObjectById(session, "sample-document-a1-dacoel");
        verifyObjectById(session, "sample-association-a1");
        verifyObjectById(session, "sample-document-a1-v20");
        verifyObjectById(session, "sample-document-a1-v13");
        verifyObjectById(session, "sample-document-a1-v12");
        verifyObjectById(session, "sample-document-a1-v11");
        verifyObjectById(session, "sample-document-a1-v10");
        verifyObjectById(session, "sample-versioncollection-a1");
        verifyObjectById(session, "sample-document-a2");
        verifyObjectById(session, "contact-1");
        verifyObjectById(session, "event-1");
        session.close();
    }
    
    private void verifyObjectById(OdmaSession session, String objId) throws Exception {
        OdmaId repoId = session.getRepositoryIds().get(0);
        OdmaObject obj = session.getObject(repoId, new OdmaId(objId), null);
        List<String> failures = OdmaTechnologyCompatibilityKit.verifyOdmaObject(obj);
        assertTrue("Failed verifying object "+obj.getId()+": "+failures, failures.isEmpty());
    }
    
    @Test
    public void testGetObjectByPath() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        verifyObjectByPath(session, "/");
        verifyObjectByPath(session, "/TestA");
        verifyObjectByPath(session, "/TestA/TestA1");
        verifyObjectByPath(session, "/TestA/TestA2");
        verifyObjectByPath(session, "/TestB");
        verifyObjectByPath(session, "/TestB/TestB1");
        verifyObjectByPath(session, "/TestB/TestB2");
        verifyObjectByPath(session, "/TestC");
        verifyObjectByPath(session, "/TestC/TestC1");
        verifyObjectByPath(session, "/TestC/TestC2");
        verifyObjectByPath(session, "/TestA/");
        verifyObjectByPath(session, "/TestA/TestA1/");
        verifyObjectByPath(session, "/TestA/TestA2/");
        verifyObjectByPath(session, "/TestB/");
        verifyObjectByPath(session, "/TestB/TestB1/");
        verifyObjectByPath(session, "/TestB/TestB2/");
        verifyObjectByPath(session, "/TestC/");
        verifyObjectByPath(session, "/TestC/TestC1/");
        verifyObjectByPath(session, "/TestC/TestC2/");
        verifyObjectByPath(session, "/HelloWorld.txt");
        verifyObjectByPath(session, "/opendma-spec-08.pdf");
        verifyObjectByPath(session, "/TestA/SomeWordfile.doc");
        verifyObjectByPath(session, "/TestA/SomeMovie.mp4");
        verifyObjectByPath(session, "/TestA/Smith, Alex");
        verifyObjectByPath(session, "/TestA/Christmas");
        verifyObjectByPath(session, "/TestB/AnotherWordfile.doc");
        verifyObjectByPath(session, "/TestB/AnotherMovie.mp4");
        verifyObjectByPath(session, "/TestC/NoContent");
        session.close();
    }
    
    private void verifyObjectByPath(OdmaSession session, String path) throws Exception {
        OdmaId repoId = session.getRepositoryIds().get(0);
        OdmaObject obj = session.getObjectByPath(repoId, path, null);
        List<String> failures = OdmaTechnologyCompatibilityKit.verifyOdmaObject(obj);
        assertTrue("Failed verifying object "+obj.getId()+": "+failures, failures.isEmpty());
    }
    
    @Test
    public void testGetType() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        verifyType(session, "tutorial", "SampleRepositoryClass");
        verifyType(session, "tutorial", "SampleFolder");
        verifyType(session, "tutorial", "SampleDocument");
        verifyType(session, "tutorial", "SampleDataContentElement");
        verifyType(session, "tutorial", "SampleReferenceContentElement");
        verifyType(session, "tutorial", "SampleVersionCollection");
        verifyType(session, "tutorial", "SampleAssociation");
        verifyType(session, "tutorial", "SampleContact");
        verifyType(session, "tutorial", "SampleEvent");
        session.close();
    }
    
    private void verifyType(OdmaSession session, String namespace, String name) throws Exception {
        OdmaId repoId = session.getRepositoryIds().get(0);
        OdmaClass clazz = session.getType(repoId, new OdmaQName(namespace,name));
        List<String> failures = OdmaTechnologyCompatibilityKit.verifyOdmaClass(clazz);
        assertTrue("Failed verifying class "+clazz.getId()+": "+failures, failures.isEmpty());
    }

    @Test
    public void testObjectSearchExpression() throws Exception {
        Adaptor adaptor = new Adaptor();
        Properties connectionProps = new Properties();
        connectionProps.put("classpathResource", "SampleRepository.xml");
        OdmaSession session = adaptor.connect(connectionProps);
        try {
            OdmaId repoId = session.getRepositoryIds().get(0);
            String query = "{\"class\":\"opendma:Object\","
                    + "\"filter\":{\"op\":\"eq\",\"property\":\"tutorial:FirstName\","
                    + "\"value\":\"Alex\"}}";
            OdmaSearchResult result = session.search(repoId, OdmaSession.QUERY_LANG_OBJECT_SEARCH_EXPRESSION, query);
            assertEquals(1, result.getSize());
            Iterator<OdmaObject> matches = result.getObjects().iterator();
            assertEquals(new OdmaId("contact-1"), matches.next().getId());
            assertFalse(matches.hasNext());
        } finally {
            session.close();
        }
    }

}
