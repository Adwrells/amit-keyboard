#include <jni.h>
#include <stdint.h>
extern size_t amit_basic(const uint8_t *, size_t, uint16_t *);

JNIEXPORT jstring JNICALL Java_amit_keyboard_NativeEngine_convert(JNIEnv *e, jclass type, jstring s) {
    if (!s) return NULL;
    jsize n = (*e)->GetStringLength(e, s);
    if (n > 48) return NULL;
    jchar input[48], output[192];
    uint8_t ascii[48];
    (*e)->GetStringRegion(e,s,0,n,input);
    if ((*e)->ExceptionCheck(e)) return NULL;
    for (int i=0;i<n;i++) {
        if (input[i]>127) return NULL;
        ascii[i]=input[i];
    }
    size_t count=amit_basic(ascii,n,output);
    return count<=192 ? (*e)->NewString(e,output,count) : NULL;
}
