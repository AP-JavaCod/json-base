package ru.objectcat.jsonstruct;

public abstract class FillInJSONAdapter implements JSONAdapter {
	
	@Override
	public JSONObject toJSON() {
		return fillIn(new JSONObject.JSONBuilder());
	}
	
	protected abstract JSONObject fillIn(JSONObject.JSONBuilder json);

}
