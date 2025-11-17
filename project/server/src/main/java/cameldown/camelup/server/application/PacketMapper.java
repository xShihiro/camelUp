package cameldown.camelup.server.application;

/**
 * Maps objects of type FromType into ToType using custom logic
 *
 * @param <FromType> Target type (in)
 * @param <ToType> Result type (out)
 */
public interface PacketMapper<FromType, ToType> {

    /**
     * map object of type FromType to ToType
     *
     * @param obj object which will be used for mapping of type FromType
     * @return mapped object of type ToType
     */
    ToType map(FromType obj);
}
