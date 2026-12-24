// The game reads its packages (*.BlueResourceiOS.lzma) piece by piece. The function that fills its buffer is replaced:
// the importer has stored the packages with zlib instead of LZMA (same 9 bytes in front), which unpacks several times faster.
#include "hsa.h"
#include <stdio.h>
#include <mutex>
#include <zlib.h>
struct Reader{z_stream z;bool open,end;uint8_t in[65536];};
static std::mutex m;static std::unordered_map<void*,Reader*>readers;
// The game's object: +12 FILE*, +16 size of the file, +20 unpacked size, +152 buffer of 1.5 MB, +164 read position in it, +168 bytes in it.
static void fill(char*o){auto at=[&](int k)->uint32_t&{return*(uint32_t*)(o+k);};FILE*f=(FILE*)at(12);Reader*r;{std::lock_guard<std::mutex>l(m);auto&x=readers[o];if(!x)x=(Reader*)calloc(1,sizeof(Reader));r=x;}
 if(ftell(f)==9){if(r->open)inflateEnd(&r->z);memset(&r->z,0,sizeof r->z);r->open=inflateInit(&r->z)==Z_OK;r->end=false;}
 if(!r->open||r->end)return;r->z.next_out=(Bytef*)at(152);r->z.avail_out=1572864;int k=Z_OK;
 while(r->z.avail_out&&k==Z_OK){if(!r->z.avail_in){r->z.next_in=r->in;r->z.avail_in=fread(r->in,1,sizeof r->in,f);if(!r->z.avail_in){k=Z_BUF_ERROR;break;}}k=inflate(&r->z,Z_NO_FLUSH);}
 at(164)=0;at(168)=1572864-r->z.avail_out;if(k==Z_OK)return;if(k!=Z_STREAM_END)LOG("package damaged: %d",k);
 inflateEnd(&r->z);r->open=false;r->end=true;std::lock_guard<std::mutex>l(m);readers.erase(o);free(r);}
void packagesHook(){static const uint8_t old[]={0xf0,0xb5,0x03,0xaf,0x4d,0xf8,0x04,0x8d};uint8_t*p=(uint8_t*)(0x120814+g_slide);if(memcmp(p,old,8)){LOG("package reader: NOT FOUND");return;}
 uint32_t c[2]={0xf000f8df,(uint32_t)(uptr)alignThunk(F(fill))};memcpy(p,c,8);} // ldr.w pc,[pc,#0]
