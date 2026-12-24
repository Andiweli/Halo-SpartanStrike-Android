// Which screen is open: the game keeps its screens in a list, the last one is on top. Used to end the app with B in the main menu.
#include "hsa.h"
double nowSec();
// The game object is not reachable by name. One of its virtual functions runs in every frame: the table entry is replaced by "note", which keeps the object and goes on to the original.
static const uptr SLOT=0xad3210,ORIGINAL=0xeffd;static const int LIST=0xd8,TYPE=0x18,ITEM=4;
static const int HOME=16;static bool loading(int t){return t==19||t==20||t==23||t==24||t==33||t==43;} // start, logos, loading, film
bool g_uiReady; // the first screen after the loading screens has been there
static char*game;static volatile double homeSince;static void(*orig)(void*,void*);
template<class T>static T at(const void*p,int o){T v;memcpy(&v,(const char*)p+o,sizeof v);return v;}
static void note(void*self,void*event){game=(char*)self;orig(self,event);}
void statesHook(){uptr*s=(uptr*)(SLOT+g_slide);if(*s!=ORIGINAL+g_slide){LOG("screen list: NOT FOUND");return;}orig=(void(*)(void*,void*))*s;*s=(uptr)alignThunk(F(note));}
// once per frame in the game's thread
void statesTick(){if(!game)return;char*l=at<char*>(game,LIST);if(!l)return;const int P=sizeof(void*);char*b=at<char*>(l,P),*e=at<char*>(l,2*P);std::string t;int top=0;for(;b&&b<e;b+=ITEM){void*s=at<void*>(b,0);if(!s)continue;top=((int(*)(void*))at<uptr>(at<void*>(s,0),TYPE))(s);t+=" "+std::to_string(top);}
 static std::string last;if(t!=last){last=t;LOG("screens:%s",t.c_str());}if(top&&!loading(top))g_uiReady=true;if(top!=HOME)homeSince=0;else if(!homeSince)homeSince=nowSec();}
// True when the main menu has been on top for a moment (the key press that led there does not count).
bool homeOpen(){double h=homeSince;return h&&nowSec()-h>0.4;}
