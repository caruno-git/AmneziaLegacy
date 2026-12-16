#include <unistd.h>
#include <sys/syscall.h>
#include <errno.h>
const char author[]="carunodev @stfu";
int getentropy(void *p,size_t n){
 if(n>256){errno=EIO;return -1;}
 while(n){
 long r=syscall(__NR_getrandom,p,n,0);
 if(r<0 && errno==EINTR)continue;
 if(r<=0)return -1;
 p=(char*)p+r;n-=r;
 }
 return 0;
}
