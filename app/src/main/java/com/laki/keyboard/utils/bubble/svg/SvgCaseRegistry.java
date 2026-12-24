package com.laki.keyboard.utils.bubble.svg;

import androidx.annotation.NonNull;

import com.laki.keyboard.utils.bubble.letters.A;
import com.laki.keyboard.utils.bubble.letters.B;
import com.laki.keyboard.utils.bubble.letters.C;
import com.laki.keyboard.utils.bubble.letters.D;
import com.laki.keyboard.utils.bubble.letters.E;
import com.laki.keyboard.utils.bubble.letters.F;
import com.laki.keyboard.utils.bubble.letters.G;
import com.laki.keyboard.utils.bubble.letters.H;
import com.laki.keyboard.utils.bubble.letters.I;
import com.laki.keyboard.utils.bubble.letters.J;
import com.laki.keyboard.utils.bubble.letters.K;
import com.laki.keyboard.utils.bubble.letters.L;
import com.laki.keyboard.utils.bubble.letters.M;
import com.laki.keyboard.utils.bubble.letters.N;
import com.laki.keyboard.utils.bubble.letters.O;
import com.laki.keyboard.utils.bubble.letters.P;
import com.laki.keyboard.utils.bubble.letters.Q;
import com.laki.keyboard.utils.bubble.letters.S;
import com.laki.keyboard.utils.bubble.letters.T;
import com.laki.keyboard.utils.bubble.letters.U;
import com.laki.keyboard.utils.bubble.letters.V;
import com.laki.keyboard.utils.bubble.letters.W;
import com.laki.keyboard.utils.bubble.letters.X;
import com.laki.keyboard.utils.bubble.letters.Y;
import com.laki.keyboard.utils.bubble.letters.Z;
import com.laki.keyboard.utils.bubble.number.N0;
import com.laki.keyboard.utils.bubble.number.N1;
import com.laki.keyboard.utils.bubble.number.N2;
import com.laki.keyboard.utils.bubble.number.N3;
import com.laki.keyboard.utils.bubble.number.N4;
import com.laki.keyboard.utils.bubble.number.N5;
import com.laki.keyboard.utils.bubble.number.N6;
import com.laki.keyboard.utils.bubble.number.N7;
import com.laki.keyboard.utils.bubble.number.N8;
import com.laki.keyboard.utils.bubble.number.N9;

import java.util.Collections;

public final class SvgCaseRegistry {

    private SvgCaseRegistry() {
    }

    @NonNull
    public static SvgCase getCase(int caseIndex) {
        switch (caseIndex) {
            case 0: return A.create();
            case 1: return B.create();
            case 2: return C.create();
            case 3: return D.create();
            case 4: return E.create();
            case 5: return F.create();
            case 6: return G.create();
            case 7: return H.create();
            case 8: return I.create();
            case 9: return J.create();
            case 10: return K.create();
            case 11: return L.create();
            case 12: return M.create();
            case 13: return N.create();
            case 14: return O.create();
            case 15: return P.create();
            case 16: return Q.create();
            case 17: return com.laki.keyboard.utils.bubble.letters.R.create();
            case 18: return S.create();
            case 19: return T.create();
            case 20: return U.create();
            case 21: return V.create();
            case 22: return W.create();
            case 23: return X.create();
            case 24: return Y.create();
            case 25: return Z.create();
            default: return emptyCase();
        }
    }

    @NonNull
    public static SvgCase getNumberCase(int digit) {
        switch (digit) {
            case 0: return N0.create();
            case 1: return N1.create();
            case 2: return N2.create();
            case 3: return N3.create();
            case 4: return N4.create();
            case 5: return N5.create();
            case 6: return N6.create();
            case 7: return N7.create();
            case 8: return N8.create();
            case 9: return N9.create();
            default: return emptyCase();
        }
    }

    @NonNull
    private static SvgCase emptyCase() {
        return new SvgCase(
                1f,
                1f,
                Collections.<Layer>emptyList()
        );
    }
}

