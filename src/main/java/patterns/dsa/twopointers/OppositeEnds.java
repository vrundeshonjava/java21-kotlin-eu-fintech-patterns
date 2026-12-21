package patterns.dsa.twopointers;

import java.math.BigDecimal;
import java.util.Arrays;


public class OppositeEnds {

    /**
     * Finds two distinct indices in a sorted array of monetary amounts (in minor units/cents)
     * whose sum equals the specified target amount using opposite-end two pointers.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space.
     * <p><b>Safety:</b> Uses {@link BigDecimal} for addition to prevent 64-bit {@code long} overflow.
     *
     * @param amounts     ascending sorted array of settlement amounts in minor units (may include negative refunds)
     * @param targetCents target batch total in minor units
     * @return a 2-element array {@code [leftIndex, rightIndex]} with {@code leftIndex < rightIndex},
     *         or an empty array if no matching pair exists or input has fewer than 2 elements
     *
     *  ex. amounts = [100, 200, 400, 600, 900], targetCents = 800   -> return int[]{1,3}  = 200+600
     */
    public static int[] findSortedPairSum(long[] amounts,long targetCents){

        if(amounts ==null || amounts.length <2){
            return new int[]{};
        }
        BigDecimal target=BigDecimal.valueOf(targetCents);
        int left=0;
        int right=amounts.length -1;

        while (left<right){
            BigDecimal sum=BigDecimal.valueOf(amounts[left])
                    .add(BigDecimal.valueOf(amounts[right]));
            int cmp=sum.compareTo(target);

            if(cmp==0){
                return new int[]{left,right};
            }
            else if(cmp<0){
                left++;
            }else{
                right--;
            }

        }
        return new int[]{};
    }

}
