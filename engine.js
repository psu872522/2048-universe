// Java C2048의 한 줄 압축 → 병합 → 결과 기록 규칙을 웹에 이식.
(function(root){
 const names=['CLASSIC','EASY','NORMAL','HARD'],limits=[-1,200,100,50];
 function spawn(board,rng=Math.random){const free=[];for(let r=0;r<4;r++)for(let c=0;c<4;c++)if(board[r][c]===0)free.push([r,c]);if(!free.length)return;const [r,c]=free[Math.floor(rng()*free.length)];board[r][c]=rng()<.9?2:4;}
 function fresh(mode=0,rng=Math.random){const board=Array.from({length:4},()=>[0,0,0,0]);spawn(board,rng);spawn(board,rng);return {board,mode,remaining:limits[mode],score:0,active:true,won:false};}
 function coords(d,line,i){if(d===0)return[line,i];if(d===1)return[line,3-i];if(d===2)return[i,line];return[3-i,line];}
 function over(board){for(let r=0;r<4;r++)for(let c=0;c<4;c++){const n=board[r][c];if(!n||(r<3&&n===board[r+1][c])||(c<3&&n===board[r][c+1]))return false;}return true;}
 function move(state,d,rng=Math.random){if(!state.active||state.remaining===0||over(state.board))return {changed:false,merged:[],combo:0};let changed=false,merged=[],gain=0;for(let line=0;line<4;line++){const pos=Array.from({length:4},(_,i)=>coords(d,line,i));const old=pos.map(([r,c])=>state.board[r][c]);const compact=old.filter(n=>n!==0);const result=[];for(let i=0;i<compact.length;i++){let n=compact[i];if(i+1<compact.length&&n===compact[i+1]){n*=2;i++;gain+=n;merged.push(pos[result.length].join(','));}result.push(n);}while(result.length<4)result.push(0);pos.forEach(([r,c],i)=>{if(old[i]!==result[i])changed=true;state.board[r][c]=result[i];});}if(changed){state.score+=gain;if(state.remaining>0)state.remaining--;spawn(state.board,rng);if(over(state.board)||state.remaining===0)state.active=false;}return{changed,merged,combo:merged.length};}
 const api={names,limits,spawn,fresh,over,move};if(typeof module!=='undefined')module.exports=api;else root.Engine=api;
})(globalThis);
