#define _POSIX_C_SOURCE 200809L
#include <linux/uhid.h>
#include <linux/input.h>
#include <unistd.h>
#include <fcntl.h>
#include <poll.h>
#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <stdint.h>

static const unsigned char descriptor[] = {
 0x05,0x01,0x09,0x06,0xa1,0x01,
 0x05,0x07,0x19,0xe0,0x29,0xe7,0x15,0x00,0x25,0x01,0x75,0x01,0x95,0x08,0x81,0x02,
 0x95,0x01,0x75,0x08,0x81,0x01,
 0x95,0x06,0x75,0x08,0x15,0x00,0x25,0x65,0x05,0x07,0x19,0x00,0x29,0x65,0x81,0x00,
 0xc0
};
static void pause_ms(int ms) {
 struct timespec t={ms/1000,(long)(ms%1000)*1000000L};
 while(nanosleep(&t,&t)<0&&errno==EINTR){}
}
static int emit(int fd,struct uhid_event *e) {
 ssize_t n; do {n=write(fd,e,sizeof(*e));}while(n<0&&errno==EINTR);
 return n==(ssize_t)sizeof(*e)?0:-1;
}
static void drain(int fd) {
 struct uhid_event e;while(read(fd,&e,sizeof(e))>0){}
}
static int report(int fd,int key) {
 struct uhid_event e;memset(&e,0,sizeof(e));e.type=UHID_INPUT2;e.u.input2.size=8;
 e.u.input2.data[2]=(unsigned char)key;return emit(fd,&e);
}
static int valid(const char *s){
 size_t n=strlen(s);if(n<1||n>64)return 0;
 for(size_t i=0;i<n;i++)if(s[i]<'A'||s[i]>'Z')return 0;
 return 1;
}
int main(void){
 setvbuf(stdout,NULL,_IOLBF,0);
 int fd=open("/dev/uhid",O_RDWR|O_CLOEXEC|O_NONBLOCK);
 if(fd<0){printf("FOX_ERR open: %s\n",strerror(errno));return 1;}
 struct uhid_event e;memset(&e,0,sizeof(e));e.type=UHID_CREATE2;
 snprintf((char*)e.u.create2.name,sizeof(e.u.create2.name),"FoxKeys III UHID");
 snprintf((char*)e.u.create2.phys,sizeof(e.u.create2.phys),"foxkeys/input0");
 e.u.create2.rd_size=sizeof(descriptor);memcpy(e.u.create2.rd_data,descriptor,sizeof(descriptor));
 e.u.create2.bus=BUS_USB;e.u.create2.vendor=0x1209;e.u.create2.product=0xf031;e.u.create2.version=1;
 if(emit(fd,&e)<0){printf("FOX_ERR create: %s\n",strerror(errno));close(fd);return 2;}
 int started=0;
 for(int i=0;i<30&&!started;i++){
  struct pollfd p={fd,POLLIN,0};
  if(poll(&p,1,200)>0){struct uhid_event v;ssize_t n;while((n=read(fd,&v,sizeof(v)))>0){if(v.type==UHID_START||v.type==UHID_OPEN)started=1;}}
 }
 if(!started){puts("FOX_ERR kernel did not acknowledge keyboard");goto cleanup;}
 pause_ms(1200);drain(fd);puts("FOX_READY");
 char line[96];
 while(fgets(line,sizeof(line),stdin)){
  line[strcspn(line,"\r\n")]=0;
  if(!strcmp(line,"QUIT"))break;
  int ms=0;char code[65]={0},extra;
  if(sscanf(line,"%d %64s %c",&ms,code,&extra)!=2||(ms!=80&&ms!=150)||!valid(code)){puts("FOX_ERR invalid command");continue;}
  int ok=1;
  for(size_t i=0;code[i];i++){
   drain(fd);
   if(report(fd,4+code[i]-'A')<0){ok=0;break;}
   pause_ms(ms);
   if(report(fd,0)<0){ok=0;break;}
   pause_ms(ms);
  }
  if(!ok){report(fd,0);printf("FOX_ERR report: %s\n",strerror(errno));break;}
  printf("FOX_SENT %s\n",code);
 }
cleanup:
 report(fd,0);memset(&e,0,sizeof(e));e.type=UHID_DESTROY;emit(fd,&e);close(fd);return 0;
}