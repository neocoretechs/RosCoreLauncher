package com.neocoretechs.roscore;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.ros.RosCore;
import org.ros.internal.loader.CommandLineLoader;
import org.ros.namespace.GraphName;

import org.ros.node.DefaultNodeMainExecutor;
import org.ros.node.NodeConfiguration;
import org.ros.node.NodeMainExecutor;

/**
 * Start the ROS core programmatically. This is the NeoCoreTechs RosCore, which merely
 * wraps org.ros.RosCore with some syntactic gingerbread. 
 * @author Jonathan Groff (C) NeoCoreTechs 2015,2021
 *
 */
public class Core {
	private static volatile Core instance = null;
	protected RosCore rosCore;
	protected NodeConfiguration nodeConfiguration;
	protected NodeMainExecutor nodeMainExecutor;
	public static String host;
	public static Core getInstance() {
		synchronized(Core.class) { 
			if( instance == null ) {
				instance = new Core();
			}
		}
		return instance;
	}
	private Core() {}
	
	public RosCore getRosCore() {
		return rosCore;
	}
	public NodeConfiguration getNodeConfiguration() {
		return nodeConfiguration;
	}
	public NodeMainExecutor getNodeMainExecutor() {
		return nodeMainExecutor;
	}

	public void setUp() throws InterruptedException {
			try {
				host = InetAddress.getLocalHost().getHostName();
			} catch (UnknownHostException e) {
				e.printStackTrace();
				System.exit(1);
			}
		    rosCore = RosCore.newPublic(host,NodeConfiguration.MAIN_PORT); // bind port
		    rosCore.start();
		    assert(rosCore.awaitStart(1, TimeUnit.SECONDS));
		    nodeMainExecutor = DefaultNodeMainExecutor.newDefault();
		    nodeConfiguration = NodeConfiguration.newPublic(GraphName.newAnonymous().toString(), host, rosCore.getUri(), Thread.currentThread().getContextClassLoader());
		    System.out.println("ROS Core Uri:"+rosCore.getUri());
	 }

	 public void setUp(String[] bindArgs) throws InterruptedException {
		CommandLineLoader cl = new CommandLineLoader(Arrays.asList(bindArgs));
		cl.build();
		InetSocketAddress masterUri = cl.getMasterUri();
		host = masterUri.getHostString();
	    rosCore.start();
	    assert(rosCore.awaitStart(1, TimeUnit.SECONDS));
	    nodeMainExecutor = DefaultNodeMainExecutor.newDefault();
	    nodeConfiguration = NodeConfiguration.newPublic(GraphName.newAnonymous().toString(), host, rosCore.getUri(), Thread.currentThread().getContextClassLoader());
	    System.out.println("ROS Core Uri:"+rosCore.getUri());
	 }
	 
	 public void tearDown() {
		  nodeMainExecutor.shutdown();
		  rosCore.shutdown();
	 }
	 
	 public static void main(String[] args) throws Exception {
		 if( args.length < 1) {
			 Core.getInstance().setUp();
			 return;
		 }
		 Core.getInstance().setUp(args);			
	 }
}
