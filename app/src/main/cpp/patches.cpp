// Changes to the original game: no Microsoft account, no sign-in screen and no mention of it in the main menu.
// Code is changed in memory only. The menu file is changed in the app's own copy of the game data, once.
#include "hsa.h"
#include <sys/system_properties.h>
// For tests: "setprop debug.hss.test 1" opens all missions and uses a save folder of its own (Documents-test), the player's save stays untouched.
bool testMode(){char b[PROP_VALUE_MAX]="";__system_property_get("debug.hss.test",b);return b[0]=='1';}
struct Patch{const char*what;std::string from,to;};
static std::string hex(const char*h){std::string r;for(;h[0]&&h[1];h+=2){char b[3]={h[0],h[1],0};r+=(char)strtol(b,nullptr,16);}return r;}
static bool apply(char*d,size_t n,const Patch&p){void*a=memmem(d,n,p.from.data(),p.from.size());
 if(!a){LOG("patch %s: %s",p.what,memmem(d,n,p.to.data(),p.to.size())?"already there":"NOT FOUND");return false;}
 if(memmem((char*)a+1,d+n-(char*)a-1,p.from.data(),p.from.size())){LOG("patch %s: not unique, left out",p.what);return false;}
 memcpy(a,p.to.data(),p.to.size());LOG("patch %s: done",p.what);return true;}
void packagesHook();
void patchCode(char*text,size_t n){
 packagesHook();
 // The callback that receives the setting "IsRememberDontSignInEnabled" (the game's own "never sign in" button) always stores "on".
 if(testMode())for(size_t o:{0x368cau}){unsigned short*c=(unsigned short*)(text+(o+g_slide-(uptr)text));if(c[0]==0x2d01&&c[1]==0xbf08){c[0]=0x42ad;LOG("test: all missions open");}} // the game's own setting "UnlockAllMissions"
 // The game asks for "touch or controller" at every start. The app follows the input that is used, so it counts as one: movs r0,#1; nop
 {unsigned short*c=(unsigned short*)(0x2a43c+g_slide);if(c[0]==0xf1c6&&c[1]==0xf99a){c[0]=0x2001;c[1]=0xbf00;LOG("patch input question: done");}else LOG("patch input question: NOT FOUND");}
 // movs r1,#1; strb.w r1,[r0,#0x96]; movs r1,#2; str.w r1,[r0,#0x8c]; bx lr
 apply(text,n,{"never sign in",hex("0a683ab98968096809780029"  "18bf012180f896100221c0f88c107047"),hex("012180f896100221c0f88c10704700bf00bf00bf00bf00bf00bf00bf")});
}
void patchData(){std::string f=g_bundle+"/Scaleform/GFx/menu.gfx";FILE*h=fopen(f.c_str(),"rb");if(!h){LOG("patch: no %s",f.c_str());return;}
 std::string d;char b[16384];size_t k;while((k=fread(b,1,sizeof b,h))>0)d.append(b,k);fclose(h);bool c=false;
 // HomeScreenWidget.setupAccountButtons: hide the panel "not signed in to Xbox Live" (m_HeaderPanel.visible=false) and leave out the button for signing in
 c|=apply(&d[0],d.size(),{"account buttons",hex("d0661cd2762a761203000029d376d2762a761204000029620476462b0229d0462c0029d06624120a0000d0d066236204462d0229"),hex("d0661c27615c020202020202020202020202020202020202020202020202d0462c0029d06624120a0000d02702026204462d0229")});
 if(!c)return;std::string t=f+".new";h=fopen(t.c_str(),"wb");if(!h)return;bool ok=fwrite(d.data(),1,d.size(),h)==d.size();ok=!fclose(h)&&ok;if(ok&&!rename(t.c_str(),f.c_str()))LOG("menu file changed");else{remove(t.c_str());LOG("menu file could not be written");}}
