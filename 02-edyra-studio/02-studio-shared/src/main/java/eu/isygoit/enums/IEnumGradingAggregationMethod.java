package eu.isygoit.enums;

public interface IEnumGradingAggregationMethod {

    enum Types implements IEnum {
        MEAN,
        WEIGHTED_MEAN;

        @Override
        public String meaning() {
            return name();
        }
    }
}
