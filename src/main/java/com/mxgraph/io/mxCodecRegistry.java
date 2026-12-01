/**
 * Copyright (c) 2007, Gaudenz Alder
 */
package com.mxgraph.io;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.mxgraph.model.mxGraphModel.mxCollapseChange;
import com.mxgraph.model.mxGraphModel.mxGeometryChange;
import com.mxgraph.model.mxGraphModel.mxStyleChange;
import com.mxgraph.model.mxGraphModel.mxValueChange;
import com.mxgraph.model.mxGraphModel.mxVisibleChange;

/**
 * Singleton class that acts as a global registry for codecs. See
 * {@link mxCodec} for an example.
 * 
 * Names read from XML are only resolved to classes that are allowed: classes
 * whose package was added with {@link #addPackage(String)} or that were
 * added with {@link #addAllowedClass(String)}. Any other name is never
 * loaded nor instantiated.
 */
public class mxCodecRegistry
{

	private static final Logger log = Logger.getLogger(mxCodecRegistry.class.getName());

	/**
	 * Maps from constructor names to codecs.
	 */
	protected static Map<String, mxObjectCodec> codecs = new ConcurrentHashMap<>();

	/**
	 * Maps from classnames to codecnames.
	 */
	protected static Map<String, String> aliases = new ConcurrentHashMap<>();

	/**
	 * Holds the list of known packages. Packages are used to prefix short
	 * class names (eg. mxCell) in XML markup. Classes in these packages are
	 * allowed to be created from XML.
	 */
	protected static List<String> packages = new ArrayList<String>();

	/**
	 * Fully qualified names of classes outside of {@link #packages} that are
	 * allowed to be created from XML.
	 */
	protected static Set<String> allowedClasses = ConcurrentHashMap.newKeySet();

	// Registers the known codecs and package names
	static
	{
		addPackage("com.mxgraph");
		addPackage("com.mxgraph.util");
		addPackage("com.mxgraph.model");
		addPackage("com.mxgraph.view");
		addPackage("java.lang");
		addPackage("java.util");

		register(new mxObjectCodec(new ArrayList<Object>()));
		register(new mxModelCodec());
		register(new mxCellCodec());
		register(new mxStylesheetCodec());

		register(new mxRootChangeCodec());
		register(new mxChildChangeCodec());
		register(new mxTerminalChangeCodec());
		register(new mxGenericChangeCodec(new mxValueChange(), "value"));
		register(new mxGenericChangeCodec(new mxStyleChange(), "style"));
		register(new mxGenericChangeCodec(new mxGeometryChange(), "geometry"));
		register(new mxGenericChangeCodec(new mxCollapseChange(), "collapsed"));
		register(new mxGenericChangeCodec(new mxVisibleChange(), "visible"));
	}

	/**
	 * Registers a new codec and associates the name of the template constructor
	 * in the codec with the codec object. Automatically creates an alias if the
	 * codename and the classname are not equal.
	 */
	public static mxObjectCodec register(mxObjectCodec codec)
	{
		if (codec != null)
		{
			String name = codec.getName();
			codecs.put(name, codec);

			String classname = getName(codec.getTemplate());

			if (!classname.equals(name))
			{
				addAlias(classname, name);
			}
		}

		return codec;
	}

	/**
	 * Adds an alias for mapping a classname to a codecname.
	 */
	public static void addAlias(String classname, String codecname)
	{
		aliases.put(classname, codecname);
	}

	/**
	 * Returns a codec that handles the given object, which can be an object
	 * instance or an XML node.
	 * 
	 * @param name Java class name.
	 */
	public static mxObjectCodec getCodec(String name)
	{
		String tmp = aliases.get(name);

		if (tmp != null)
		{
			name = tmp;
		}

		mxObjectCodec codec = codecs.get(name);

		// Registers a new default codec for the given name
		// if no codec has been previously defined.
		if (codec == null)
		{
			Object instance = getInstanceForName(name);

			if (instance != null)
			{
				try
				{
					codec = new mxObjectCodec(instance);
					register(codec);
				}
				catch (Exception e)
				{
					log.log(Level.FINEST, "Failed to create and register a codec for the name: " + name, e);
				}
			}
			else
			{
				log.log(Level.FINEST, "Failed to create codec for " + name);
			}
		}

		return codec;
	}

	/**
	 * Adds the given package name to the list of known package names.
	 * 
	 * @param packagename Name of the package to be added.
	 */
	public static void addPackage(String packagename)
	{
		packages.add(packagename);
	}

	/**
	 * Allows the class with the given fully qualified name to be created from
	 * XML even if its package was not added with {@link #addPackage(String)}.
	 * 
	 * @param classname Fully qualified name of the class, eg.
	 * <code>com.example.Node</code>. Nested classes use <code>$</code>.
	 */
	public static void addAllowedClass(String classname)
	{
		allowedClasses.add(classname);
	}

	/**
	 * Returns true if the class with the given fully qualified name may be
	 * created from XML, that is, if it was added with
	 * {@link #addAllowedClass(String)} or if its package is in the list of
	 * known packages. Subpackages of a known package are not allowed.
	 * 
	 * @param classname Fully qualified name of the class.
	 */
	public static boolean isAllowedClass(String classname)
	{
		if (allowedClasses.contains(classname))
		{
			return true;
		}

		int dot = classname.lastIndexOf('.');

		return dot > 0 && packages.contains(classname.substring(0, dot));
	}

	/**
	 * Creates and returns a new instance for the given class name.
	 * 
	 * @param name Name of the class to be instantiated.
	 * @return Returns a new instance of the given class.
	 */
	public static Object getInstanceForName(String name)
	{
		Class<?> clazz = getClassForName(name);

		if (clazz != null)
		{
			if (clazz.isEnum())
			{
				// For an enum, use the first constant as the default instance
				return clazz.getEnumConstants()[0];
			}
			else
			{
				try
				{
					return clazz.getDeclaredConstructor().newInstance();
				}
				catch (Exception e)
				{
					log.log(Level.FINEST, "Failed to construct class instance for " + name, e);
				}
			}
		}

		log.log(Level.FINEST, "Failed to construct instance for " + name);

		return null;
	}

	/**
	 * Returns the allowed class that corresponds to the given name. The name
	 * is used as is and prefixed with each known package. Names that do not
	 * resolve to an allowed class (see {@link #isAllowedClass(String)}) are
	 * never loaded.
	 * 
	 * @param name Fully qualified or package-relative class name.
	 * @return Returns the class for the given name or null if no allowed class
	 * has that name.
	 */
	public static Class<?> getClassForName(String name)
	{
		Class<?> clazz = loadAllowedClass(name);

		for (int i = 0; clazz == null && i < packages.size(); i++)
		{
			clazz = loadAllowedClass(packages.get(i) + "." + name);
		}

		if (clazz == null)
		{
			log.log(Level.FINEST, "Class " + name + " not found or not allowed");
		}

		return clazz;
	}

	/**
	 * Loads the class with the given fully qualified name if it is allowed.
	 */
	private static Class<?> loadAllowedClass(String classname)
	{
		if (isAllowedClass(classname))
		{
			try
			{
				return Class.forName(classname);
			}
			catch (Exception e)
			{
				log.log(Level.FINEST, "Failed to get a class object for " + classname, e);
			}
		}

		return null;
	}

	/**
	 * Returns the name that identifies the codec associated
	 * with the given instance..
	 *
	 * The I/O system uses unqualified classnames, eg. for a
	 * <code>com.mxgraph.model.mxCell</code> this returns
	 * <code>mxCell</code>.
	 * 
	 * @param instance Instance whose node name should be returned.
	 * @return Returns a string that identifies the codec.
	 */
	public static String getName(Object instance)
	{
		Class<? extends Object> type = instance.getClass();

		if (type.isArray() || Collection.class.isAssignableFrom(type)
				|| Map.class.isAssignableFrom(type))
		{
			return "Array";
		}
		else
		{
			if (packages.contains(type.getPackage().getName()))
			{
				return type.getSimpleName();
			}
			else
			{
				return type.getName();
			}
		}
	}

}
