/**
 * @author Moyling @ Sedona Projects
 */
package org.sedona.listeners;

import org.sedona.actions.ActionTask;

public interface FormatListener
{
	String decode(ActionTask p0, double p1, String p2);
	
	String encode(ActionTask p0, double p1, String p2);
}